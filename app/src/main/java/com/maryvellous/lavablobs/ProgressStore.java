package com.maryvellous.lavablobs;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * No account, backend or analytics SDK. Records of local test sessions are
 * stored on the device and can be exported explicitly for balancing.
 */
final class ProgressStore {
    private static final String NAME="lava_blobs";
    private final SharedPreferences prefs;
    private final Context context;

    ProgressStore(Context context) {
        this.context=context;
        prefs=context.getSharedPreferences(NAME,Context.MODE_PRIVATE);
    }
    // Old scoring records stay stored as history; comparisons are only
    // between runs using the new base-10 curve.
    long record(int id) {return prefs.getLong("record_v2_"+id,0L);}
    boolean cleared(int id) {return prefs.getBoolean("clear_"+id,false);}
    int extras(int id) {return Integer.bitCount(prefs.getInt("extras_mask_"+id,0));}
    int highestUnlocked() {
        for(int i=0;i<GameSpec.LEVELS.length;i++) {
            if(!cleared(i))return i;
        }
        return GameSpec.LEVELS.length-1;
    }

    void save(GameSpec spec,BlobWorld world,boolean finished) {
        save(spec,world,finished,world.time);
    }

    void save(GameSpec spec,BlobWorld world,boolean finished,float activeSeconds) {
        int extraMask=spec.extrasMask(world.score,world.maxTierReached,world.mergeCount);
        SharedPreferences.Editor editor=prefs.edit();
        if(world.score>record(spec.id))editor.putLong("record_v2_"+spec.id,world.score);
        if(!spec.endless&&!spec.trial) {
            if(finished&&spec.passed(world.score))editor.putBoolean("clear_"+spec.id,true);
            if(finished&&spec.passed(world.score))
                editor.putInt("extras_mask_"+spec.id,
                        prefs.getInt("extras_mask_"+spec.id,0)|extraMask);
        }
        editor.apply();
        try{
            JSONObject session=PlaytestReport.session(spec,world,finished,activeSeconds,currentVersion(),System.currentTimeMillis());
            JSONArray old=new JSONArray(prefs.getString("session_log","[]"));
            JSONArray updated=new JSONArray();
            updated.put(session);
            for(int i=0;i<Math.min(old.length(),49);i++)updated.put(old.get(i));
            prefs.edit().putString("session_log",updated.toString()).apply();
        }catch(Exception ignored){ /* Do not interrupt an offline game. */ }
    }

    private String currentVersion() {
        try {
            String version=context.getPackageManager()
                    .getPackageInfo(context.getPackageName(),0).versionName;
            return version==null?"unknown":version;
        }catch(Exception ignored){return "unknown";}
    }

    void exportReport(GameSave.Snapshot saved) {
        try{
            JSONObject active=null;
            if(saved!=null){
                JSONObject src=saved.data;
                active=new JSONObject();
                active.put("mode",saved.spec.trial?"vessel_trial":saved.spec.endless?"endless":"level");
                active.put("level",saved.spec.id);active.put("vessel",saved.spec.shape);
                if(saved.spec.storyIndex()>=0)active.put("storyLevel",saved.spec.storyIndex()+1);
                active.put("finished",false);active.put("source","paused_checkpoint");
                active.put("recoveryPending",GameSave.recoverableSnapshot(saved.spec,src));
                active.put("points",saved.points());active.put("drops",saved.drops());
                active.put("comboBonusPoints",src.optLong("comboBonusPoints",0));active.put("maxCombo",src.optInt("maxCombo",0));
                active.put("merges",src.optInt("merges"));active.put("maxSize",src.optInt("maxTier")+1);
                active.put("eraseEarned",src.optInt("eraseEarned"));active.put("eraseUsed",src.optInt("eraseUsed"));
                active.put("durationSeconds",Math.round(src.optDouble("time",0)));
                active.put("activeSeconds",Math.round(src.optDouble("activeSeconds",src.optDouble("time",0))));
                if(src.has("byTier"))active.put("mergesBySize",src.getJSONArray("byTier"));
            }
            shareReport(active);
        }catch(Exception e){exportError(e);}
    }

    void exportReport(GameSpec spec,BlobWorld world,float activeSeconds) {
        try{
            JSONObject active=PlaytestReport.session(spec,world,false,activeSeconds,currentVersion(),System.currentTimeMillis());
            active.put("source","active_game");
            active.put("recoveryPending",world.canRecoverWithPop());
            shareReport(active);
        }catch(Exception e){exportError(e);}
    }

    private void shareReport(JSONObject active) throws Exception {
        long now=System.currentTimeMillis();
        JSONObject report=PlaytestReport.export(prefs.getString("session_log","[]"),active,currentVersion(),
                android.os.Build.MODEL,android.os.Build.VERSION.SDK_INT,now);
        if(report.getInt("sessionCount")==0&&active==null){
            Toast.makeText(context,"Nessuna partita da esportare",Toast.LENGTH_SHORT).show();return;
        }
        File dir=new File(context.getCacheDir(),PlaytestFileProvider.DIRECTORY);
        if(!dir.isDirectory()&&!dir.mkdirs())throw new java.io.IOException("Cannot create export directory");
        // Clean up expired temporary exports; never remove a recent granted file.
        File[] old=dir.listFiles();
        if(old!=null)for(File file:old)if(file.getName().startsWith("lava-blob-")&&file.getName().endsWith(".json")
                &&now-file.lastModified()>7L*24*60*60*1000)file.delete();
        String name="lava-blob-"+now+"-"+UUID.randomUUID()+".json";
        File file=new File(dir,name);
        try(FileOutputStream out=new FileOutputStream(file)){
            out.write(report.toString(2).getBytes(StandardCharsets.UTF_8));
        }catch(Exception e){file.delete();throw e;}
        Uri uri=new Uri.Builder().scheme("content").authority(context.getPackageName()+".playtest").appendPath(name).build();
        Intent send=new Intent(Intent.ACTION_SEND);
        send.setType(PlaytestFileProvider.MIME);
        send.putExtra(Intent.EXTRA_STREAM,uri);
        send.setClipData(ClipData.newUri(context.getContentResolver(),name,uri));
        send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        Intent chooser=Intent.createChooser(send,"Condividi dati partite");
        chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        context.startActivity(chooser);
    }

    private void exportError(Exception e){
        android.util.Log.w("LavaExport","Cannot export game data",e);
        Toast.makeText(context,"Impossibile esportare i dati. Riprova.",Toast.LENGTH_LONG).show();
    }
}
