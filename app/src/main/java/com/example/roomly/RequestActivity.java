package com.example.roomly;
import android.os.Bundle;import android.widget.TextView;import androidx.appcompat.app.AppCompatActivity;import com.google.android.material.appbar.MaterialToolbar;import com.google.android.material.button.MaterialButton;import com.google.android.material.snackbar.Snackbar;
public class RequestActivity extends AppCompatActivity {
 public static final String EXTRA_ROOM="room",EXTRA_DATE="date",EXTRA_TIME="time";private String room,date,time;
 @Override protected void onCreate(Bundle b){super.onCreate(b);setContentView(R.layout.activity_request);room=getIntent().getStringExtra(EXTRA_ROOM);date=getIntent().getStringExtra(EXTRA_DATE);time=getIntent().getStringExtra(EXTRA_TIME);
  ((TextView)findViewById(R.id.txtRoom)).setText(room);((TextView)findViewById(R.id.txtWhen)).setText(date+" · "+time);((MaterialToolbar)findViewById(R.id.toolbar)).setNavigationOnClickListener(v->finish());((MaterialButton)findViewById(R.id.btnBack)).setOnClickListener(v->finish());((MaterialButton)findViewById(R.id.btnSend)).setOnClickListener(v->send());
 }
 private void send(){String end=String.format(java.util.Locale.UK,"%02d:%s",Integer.parseInt(time.substring(0,2))+1,time.substring(3));long id=RoomlyDb.get(this).create(room,date,time,end,Role.user(this),Role.user(this),false);if(id<0){Snackbar.make(findViewById(R.id.txtRoom),"This room is no longer available.",Snackbar.LENGTH_LONG).show();return;}setResult(RESULT_OK);finish();}
}