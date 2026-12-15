package com.example.roomly.network;
import org.json.*;import java.io.*;import java.net.*;import java.nio.charset.StandardCharsets;
/** Implements only the user CRUD endpoints documented in the supplied COMP2000 API PDF. */
public final class Comp2000ApiClient {
 public static final String BASE_URL="http://10.240.72.69/comp2000/coursework/";private final int timeout;
 public Comp2000ApiClient(){timeout=12000;}
 public ApiResult<String> createStudent(String sid){return request("POST","create_student/"+seg(sid),null);}
 public ApiResult<String> createUser(String sid,User u){return request("POST","create_user/"+seg(sid),u.json());}
 public ApiResult<String> readAllUsers(String sid){return request("GET","read_all_users/"+seg(sid),null);}
 public ApiResult<String> readUser(String sid,String uid){return request("GET","read_user/"+seg(sid)+"/"+seg(uid),null);}
 public ApiResult<String> updateUser(String sid,String uid,User u){return request("PUT","update_user/"+seg(sid)+"/"+seg(uid),u.json());}
 public ApiResult<String> deleteUser(String sid,String uid){return request("DELETE","delete_user/"+seg(sid)+"/"+seg(uid),null);}
 private ApiResult<String> request(String method,String path,JSONObject body){HttpURLConnection c=null;try{c=(HttpURLConnection)new URL(BASE_URL+path).openConnection();c.setRequestMethod(method);c.setConnectTimeout(timeout);c.setReadTimeout(timeout);c.setRequestProperty("Accept","application/json");if(body!=null){c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json");try(OutputStream o=c.getOutputStream()){o.write(body.toString().getBytes(StandardCharsets.UTF_8));}}int code=c.getResponseCode();InputStream in=code>=200&&code<400?c.getInputStream():c.getErrorStream();StringBuilder s=new StringBuilder();if(in!=null)try(BufferedReader r=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8))){String line;while((line=r.readLine())!=null)s.append(line);}if(code>=200&&code<300)return ApiResult.ok(code,s.toString());return ApiResult.error(code,s.toString());}catch(Exception e){return ApiResult.error(-1,e.getMessage()==null?"Network error":e.getMessage());}finally{if(c!=null)c.disconnect();}}
 private static String seg(String s){if(s==null||s.trim().isEmpty())throw new IllegalArgumentException("Missing API path parameter");try{return java.net.URLEncoder.encode(s.trim(),"UTF-8").replace("+","%20");}catch(Exception e){throw new IllegalArgumentException(e);}}
 public static final class User{public final String username,password,firstname,lastname,email,contact,usertype;public User(String u,String p,String f,String l,String e,String c,String t){username=u;password=p;firstname=f;lastname=l;email=e;contact=c;usertype=t;}JSONObject json(){JSONObject j=new JSONObject();try{j.put("username",username);j.put("password",password);j.put("firstname",firstname);j.put("lastname",lastname);j.put("email",email);j.put("contact",contact);j.put("usertype",usertype);}catch(JSONException ignored){}return j;}}
}