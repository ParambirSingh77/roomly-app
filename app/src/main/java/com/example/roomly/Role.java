package com.example.roomly;
import android.content.Context;
public final class Role {
 private static final String P="roomly_role";
 private Role(){}
 public static void save(Context c,String user,String role){c.getSharedPreferences(P,0).edit().putString("user",user).putString("role",role).apply();}
 public static String user(Context c){return c.getSharedPreferences(P,0).getString("user","");}
 public static String get(Context c){return c.getSharedPreferences(P,0).getString("role","");}
 public static boolean isManager(Context c){return "MANAGER".equals(get(c));}
 public static void clear(Context c){c.getSharedPreferences(P,0).edit().clear().apply();}
}