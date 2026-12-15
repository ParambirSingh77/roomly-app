package com.example.roomly;
import android.view.*;import android.widget.*;import androidx.annotation.NonNull;import androidx.recyclerview.widget.RecyclerView;import java.util.*;
public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.Holder>{
 public interface Listener{void onClick(Booking b);}private final List<Booking> data=new ArrayList<>();private final Listener listener;
 public BookingAdapter(Listener l){listener=l;}public void setBookings(List<Booking> rows){data.clear();data.addAll(rows);notifyDataSetChanged();}
 @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup p,int t){LinearLayout box=new LinearLayout(p.getContext());box.setPadding(18,14,18,14);box.setOrientation(LinearLayout.VERTICAL);TextView title=new TextView(p.getContext());title.setTextSize(17);box.addView(title);TextView detail=new TextView(p.getContext());box.addView(detail);Button action=new Button(p.getContext());action.setText("Cancel booking");box.addView(action);return new Holder(box,title,detail,action);}
 @Override public void onBindViewHolder(@NonNull Holder h,int pos){Booking b=data.get(pos);h.title.setText(b.getRoom());h.detail.setText(b.getDate()+" · "+b.getTime()+" · "+b.getStatus().replace('_',' '));h.action.setOnClickListener(v->listener.onClick(b));}
 @Override public int getItemCount(){return data.size();}
 static class Holder extends RecyclerView.ViewHolder{TextView title,detail;Button action;Holder(View v,TextView t,TextView d,Button a){super(v);title=t;detail=d;action=a;}}
}