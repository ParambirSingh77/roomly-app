package com.example.roomly;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/** Manager-only workspace: overview, direct booking, request decisions and cancellations. */
public class ManagerActivity extends AppCompatActivity {
    private RoomlyDb db; private LinearLayout content; private String date="",start="09:00",end="10:00";
    @Override protected void onCreate(Bundle b){super.onCreate(b);if(!Role.isManager(this)){finish();return;} db=RoomlyDb.get(this);
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(20,12,20,12);
        MaterialToolbar bar=new MaterialToolbar(this);bar.setTitle("Roomly · Manager");bar.setSubtitle(Role.user(this));bar.setNavigationIcon(android.R.drawable.ic_lock_power_off);bar.setNavigationOnClickListener(v->{Role.clear(this);finish();});root.addView(bar);
        ScrollView scroll=new ScrollView(this);content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);scroll.addView(content);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);render();
    }
    private TextView heading(String s){TextView t=new TextView(this);t.setText(s);t.setTextSize(20);t.setTypeface(null,1);t.setPadding(0,22,0,8);content.addView(t);return t;}
    private TextView label(String s){TextView t=new TextView(this);t.setText(s);t.setTextSize(14);t.setPadding(0,8,0,4);content.addView(t);return t;}
    private Button button(String s,LinearLayout parent,Runnable r){Button b=new Button(this);b.setText(s);parent.addView(b);b.setOnClickListener(v->r.run());return b;}
    private void render(){content.removeAllViews();List<String[]> rows=db.allRows();int occupied=0;for(String[] x:rows)if("CONFIRMED".equals(x[6]))occupied++;
        heading("Workspace overview");label("7 spaces · "+occupied+" confirmed bookings · "+db.requests().size()+" requests awaiting action");
        button("Create a booking",content,this::createBooking);
        button("Manage API users",content,()->startActivity(new android.content.Intent(this,ApiManagementActivity.class)));
        heading("Room status");
        for(String roomName:db.allRooms()){
            String status="Vacant";
            for(String[] booking:rows) if(roomName.equals(booking[1]) && "CONFIRMED".equals(booking[6])) { status="Has confirmed bookings"; break; }
            label(roomName+"  ·  "+status);
        }
        heading("Booking and cancellation requests");
        List<String[]> requests=db.requests();if(requests.isEmpty())label("No requests waiting for review.");
        for(String[] x:requests){LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setPadding(12,8,12,8);card.setBackgroundResource(android.R.drawable.dialog_holo_light_frame);content.addView(card);
            TextView info=new TextView(this);info.setText(x[1]+" · "+x[2]+" · "+x[3]+"–"+x[4]+"\n"+x[5]+" · "+x[6].replace('_',' '));info.setTextSize(15);card.addView(info);
            if("PENDING".equals(x[6])){button("Approve",card,()->{db.setStatus(Integer.parseInt(x[0]),"CONFIRMED");render();});button("Reject",card,()->{db.setStatus(Integer.parseInt(x[0]),"REJECTED");render();});}
            else button("Confirm cancellation",card,()->{db.setStatus(Integer.parseInt(x[0]),"CANCELLED");render();});
        }
        heading("All room bookings");if(rows.isEmpty())label("No bookings have been made yet.");
        for(String[] x:rows){LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setPadding(12,8,12,8);content.addView(card);label(x[1]+" · "+x[2]+" · "+x[3]+"–"+x[4]+"\n"+x[5]+" · "+x[6]);button("Cancel / remove booking",card,()->new MaterialAlertDialogBuilder(this).setTitle("Remove booking?").setMessage(x[1]+" · "+x[2]).setNegativeButton("Keep",null).setPositiveButton("Remove",(d,w)->{db.setStatus(Integer.parseInt(x[0]),"CANCELLED");render();}).show());}
    }
    private void createBooking(){content.removeAllViews();heading("Create a booking");label("Room");Spinner room=new Spinner(this);List<String> names=db.allRooms();room.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names));content.addView(room);
        Button dateBtn=button("Choose date",content,()->{});dateBtn.setOnClickListener(v->{Calendar c=Calendar.getInstance();new DatePickerDialog(this,(p,y,m,d)->{date=String.format(Locale.UK,"%04d-%02d-%02d",y,m+1,d);dateBtn.setText(date);},c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH)).show();});
        Button startBtn=button("Start: 09:00",content,()->{});startBtn.setOnClickListener(v->pickTime(true,startBtn));Button endBtn=button("End: 10:00",content,()->{});endBtn.setOnClickListener(v->pickTime(false,endBtn));
        EditText owner=new EditText(this);owner.setSingleLine(true);owner.setHint("Employee username (or your own username)");content.addView(owner);
        button("Save booking",content,()->{String who=owner.getText().toString().trim();if(date.isEmpty()||who.isEmpty()){Toast.makeText(this,"Choose a date and enter a booking owner.",Toast.LENGTH_LONG).show();return;}if(start.compareTo(end)>=0){Toast.makeText(this,"End time must be after start time.",Toast.LENGTH_LONG).show();return;}long id=db.create(names.get(room.getSelectedItemPosition()),date,start,end,who,Role.user(this),true);if(id<0)Toast.makeText(this,"This room already has an overlapping booking.",Toast.LENGTH_LONG).show();else{Toast.makeText(this,"Booking created.",Toast.LENGTH_SHORT).show();render();}});
        button("Back to dashboard",content,this::render);
    }
    private void pickTime(boolean isStart,Button b){Calendar c=Calendar.getInstance();new TimePickerDialog(this,(v,h,m)->{String t=String.format(Locale.UK,"%02d:%02d",h,m);if(isStart)start=t;else end=t;b.setText((isStart?"Start: ":"End: ")+t);},c.get(Calendar.HOUR_OF_DAY),0,true).show();}
}