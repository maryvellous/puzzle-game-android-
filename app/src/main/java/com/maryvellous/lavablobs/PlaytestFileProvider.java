package com.maryvellous.lavablobs;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.File;
import java.io.FileNotFoundException;

/** Grants read-only access to individual report files, never other app data. */
public final class PlaytestFileProvider extends ContentProvider {
    static final String DIRECTORY="playtest_exports";
    static final String MIME="application/json";
    @Override public boolean onCreate(){return true;}

    private File resolve(Uri uri) throws FileNotFoundException {
        if(getContext()==null||!"content".equals(uri.getScheme())||
                !(getContext().getPackageName()+".playtest").equals(uri.getAuthority())||
                uri.getPathSegments().size()!=1||uri.getQuery()!=null||uri.getFragment()!=null)
            throw new FileNotFoundException("Invalid report URI");
        String name=uri.getLastPathSegment();
        if(name==null||!name.matches("lava-blob-[0-9]+-[0-9a-f-]{36}\\.json"))
            throw new FileNotFoundException("Invalid report filename");
        File directory=new File(getContext().getCacheDir(),DIRECTORY);
        File file=new File(directory,name);
        try{
            if(!file.getCanonicalFile().getParentFile().equals(directory.getCanonicalFile())||!file.isFile())
                throw new FileNotFoundException("Report unavailable");
        }catch(java.io.IOException e){throw new FileNotFoundException("Report unavailable");}
        return file;
    }

    @Override public String getType(Uri uri){
        try{resolve(uri);return MIME;}catch(FileNotFoundException e){return null;}
    }
    @Override public ParcelFileDescriptor openFile(Uri uri,String mode) throws FileNotFoundException {
        if(!"r".equals(mode))throw new FileNotFoundException("Read only");
        return ParcelFileDescriptor.open(resolve(uri),ParcelFileDescriptor.MODE_READ_ONLY);
    }
    @Override public Cursor query(Uri uri,String[] projection,String selection,String[] args,String sort){
        final File file;
        try{file=resolve(uri);}catch(FileNotFoundException e){return null;}
        String[] columns=projection==null?new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE}:projection;
        MatrixCursor cursor=new MatrixCursor(columns,1);
        Object[] values=new Object[columns.length];
        for(int i=0;i<columns.length;i++){
            if(OpenableColumns.DISPLAY_NAME.equals(columns[i]))values[i]=file.getName();
            else if(OpenableColumns.SIZE.equals(columns[i]))values[i]=file.length();
        }
        cursor.addRow(values);return cursor;
    }
    @Override public Uri insert(Uri uri,ContentValues values){throw new UnsupportedOperationException("Read only");}
    @Override public int update(Uri uri,ContentValues values,String selection,String[] args){throw new UnsupportedOperationException("Read only");}
    @Override public int delete(Uri uri,String selection,String[] args){throw new UnsupportedOperationException("Read only");}
}
