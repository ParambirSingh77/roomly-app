package com.example.roomly;
public class Booking {
 public static final String CONFIRMED="confirmed",PENDING="pending",CANCEL_REQUESTED="cancel_requested";
 private int id;private String room,date,time,user,status;
 public Booking(int id,String room,String date,String time,String user,String status){this.id=id;this.room=room;this.date=date;this.time=time;this.user=user;this.status=status;}
 public int getId(){return id;}public String getRoom(){return room;}public String getDate(){return date;}public String getTime(){return time;}public String getUser(){return user;}public String getStatus(){return status;}public void setStatus(String s){status=s;}
}