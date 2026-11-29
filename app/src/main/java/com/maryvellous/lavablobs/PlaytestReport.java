package com.maryvellous.lavablobs;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Versioned, explicit export: session statistics, never an autosave or trace. */
final class PlaytestReport {
    static final int RULESET=2;
    static JSONObject session(GameSpec spec,BlobWorld world,boolean finished,float activeSeconds,String version,long now) throws JSONException {
        JSONObject data=new JSONObject();
        data.put("version",version);
        data.put("scoringVersion",3);
        data.put("ruleset",RULESET);
        data.put("time",now);
        data.put("mode",spec.trial?"vessel_trial":spec.endless?"endless":"level");
        data.put("vesselHeight",Math.round(world.vessel.bottom-world.vessel.top));
        data.put("level",spec.id);
        if(spec.storyIndex()>=0)data.put("storyLevel",spec.storyIndex()+1);
        data.put("vessel",spec.shape);
        data.put("finished",finished);
        data.put("points",world.score);
        data.put("comboBonusPoints",world.comboBonusPoints);
        data.put("maxCombo",world.maxCombo);
        data.put("drops",world.dropCount);
        data.put("merges",world.mergeCount);
        data.put("maxSize",world.maxTierReached+1);
        data.put("eraseEarned",world.earnedErases);
        data.put("eraseUsed",world.usedErases);
        data.put("durationSeconds",Math.round(world.time));
        data.put("activeSeconds",Math.round(Math.max(0f,activeSeconds)));
        data.put("mergesBySize",new JSONArray(world.mergesByTier));
        return data;
    }

    static JSONObject export(String history,JSONObject active,String version,String model,int sdk,long now) throws JSONException {
        JSONArray records=new JSONArray(history);
        JSONArray limited=new JSONArray();
        for(int i=0;i<Math.min(50,records.length());i++)limited.put(records.get(i));
        JSONObject report=new JSONObject();
        report.put("schemaVersion",1);
        report.put("exportedAt",now);
        report.put("appVersion",version);
        report.put("deviceModel",model);
        report.put("androidSdk",sdk);
        report.put("currentRuleset",RULESET);
        report.put("levelTarget",500);
        report.put("popEveryPoints",BlobWorld.ERASE_EVERY_POINTS);
        report.put("sessionCount",limited.length());
        report.put("sessions",limited);
        if(active!=null)report.put("activeSession",active);
        return report;
    }
}
