package com.example.roomly;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

/** SQLite persistence boundary for room bookings. */
public final class RoomlyDb extends SQLiteOpenHelper {
    private static final String DB="roomly.db";
    private static RoomlyDb instance;
    public static synchronized RoomlyDb get(Context c){ if(instance==null) instance=new RoomlyDb(c.getApplicationContext()); return instance; }
    private RoomlyDb(Context c){ super(c,DB,null,1); }
    @Override public void onCreate(SQLiteDatabase d){
        d.execSQL("CREATE TABLE bookings(id INTEGER PRIMARY KEY AUTOINCREMENT, room TEXT NOT NULL, date TEXT NOT NULL, start_time TEXT NOT NULL, end_time TEXT NOT NULL, owner TEXT NOT NULL, requester TEXT NOT NULL, status TEXT NOT NULL, note TEXT DEFAULT '')");
        d.execSQL("CREATE INDEX booking_slot ON bookings(room,date,start_time,end_time)");
        d.execSQL("CREATE TABLE rooms(name TEXT PRIMARY KEY, kind TEXT NOT NULL)");
        String[] rooms={"Meeting Room 1","Meeting Room 2","Meeting Room 3","Meeting Room 4","Meeting Room 5","Seminar Room 1","Seminar Room 2"};
        for(String r:rooms){ ContentValues v=new ContentValues(); v.put("name",r); v.put("kind",r.startsWith("Meeting")?"Meeting":"Seminar"); d.insert("rooms",null,v); }
    }
    @Override public void onUpgrade(SQLiteDatabase d,int oldV,int newV){}
    public boolean conflict(String room,String date,String start,String end){
        try(Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(*) FROM bookings WHERE room=? AND date=? AND status IN ('PENDING','CONFIRMED','CANCEL_REQUESTED') AND start_time < ? AND end_time > ?",new String[]{room,date,end,start})){return c.moveToFirst()&&c.getInt(0)>0;}
    }
    public long create(String room,String date,String start,String end,String owner,String requester,boolean confirmed){
        SQLiteDatabase d=getWritableDatabase(); d.beginTransaction();
        try{ if(conflict(room,date,start,end)) return -1; ContentValues v=new ContentValues(); v.put("room",room);v.put("date",date);v.put("start_time",start);v.put("end_time",end);v.put("owner",owner);v.put("requester",requester);v.put("status",confirmed?"CONFIRMED":"PENDING"); long id=d.insertOrThrow("bookings",null,v); d.setTransactionSuccessful();return id; } finally{d.endTransaction();}
    }
    public List<Booking> forUser(String user){
        List<Booking> out=new ArrayList<>(); try(Cursor c=getReadableDatabase().rawQuery("SELECT id,room,date,start_time,owner,status FROM bookings WHERE owner=? ORDER BY date,start_time",new String[]{user})){while(c.moveToNext())out.add(new Booking(c.getInt(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4),legacy(c.getString(5))));} return out;
    }
    public List<String> available(String date,String start,String end){
        List<String> out=new ArrayList<>(); try(Cursor c=getReadableDatabase().rawQuery("SELECT name FROM rooms ORDER BY name",null)){while(c.moveToNext())if(!conflict(c.getString(0),date,start,end))out.add(c.getString(0));}return out;
    }
    public List<String> allRooms(){List<String> out=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery("SELECT name FROM rooms ORDER BY name",null)){while(c.moveToNext())out.add(c.getString(0));}return out;}
    public List<String[]> allRows(){
        List<String[]> out=new ArrayList<>(); try(Cursor c=getReadableDatabase().rawQuery("SELECT id,room,date,start_time,end_time,owner,status FROM bookings ORDER BY date,start_time",null)){while(c.moveToNext())out.add(new String[]{c.getString(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4),c.getString(5),c.getString(6)});}return out;
    }
    public List<String[]> requests(){List<String[]> out=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery("SELECT id,room,date,start_time,end_time,owner,status FROM bookings WHERE status IN ('PENDING','CANCEL_REQUESTED') ORDER BY date,start_time",null)){while(c.moveToNext())out.add(new String[]{c.getString(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4),c.getString(5),c.getString(6)});}return out;}
    public boolean setStatus(int id,String status){ContentValues v=new ContentValues();v.put("status",status);return getWritableDatabase().update("bookings",v,"id=?",new String[]{String.valueOf(id)})==1;}
    public boolean cancelByEmployee(int id,String user){ContentValues v=new ContentValues();v.put("status","CANCEL_REQUESTED");return getWritableDatabase().update("bookings",v,"id=? AND owner=? AND status='CONFIRMED'",new String[]{String.valueOf(id),user})==1;}
    public boolean delete(int id){return getWritableDatabase().delete("bookings","id=?",new String[]{String.valueOf(id)})==1;}
    private static String legacy(String s){if("CONFIRMED".equals(s))return Booking.CONFIRMED;if("PENDING".equals(s))return Booking.PENDING;if("CANCEL_REQUESTED".equals(s))return Booking.CANCEL_REQUESTED;return s.toLowerCase();}
}