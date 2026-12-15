package com.example.roomly;
import android.content.Intent;import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;import androidx.fragment.app.Fragment;
import com.google.android.material.appbar.MaterialToolbar;import com.google.android.material.bottomnavigation.BottomNavigationView;import com.google.android.material.dialog.MaterialAlertDialogBuilder;import com.google.android.material.snackbar.Snackbar;
public class MainActivity extends AppCompatActivity {
 private BottomNavigationView bottomNav;
 @Override protected void onCreate(Bundle b){super.onCreate(b);if(Role.isManager(this)){startActivity(new Intent(this,ManagerActivity.class));finish();return;}setContentView(R.layout.activity_main);
  MaterialToolbar toolbar=findViewById(R.id.toolbar);toolbar.setSubtitle(Role.user(this));
  bottomNav=findViewById(R.id.bottomNav);bottomNav.setOnItemSelectedListener(item->{int id=item.getItemId();if(id==R.id.nav_rooms){showFragment(new RoomsFragment());return true;}if(id==R.id.nav_bookings){showFragment(new MyBookingsFragment());return true;}if(id==R.id.nav_logout){askToLogout();return false;}return false;});
  getSupportFragmentManager().setFragmentResultListener("requestSent",this,(k,r)->{bottomNav.setSelectedItemId(R.id.nav_bookings);Snackbar.make(findViewById(R.id.fragmentContainer),R.string.request_sent,Snackbar.LENGTH_LONG).show();});
  if(b==null)showFragment(new RoomsFragment());
 }
 private void showFragment(Fragment f){getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainer,f).commit();}
 private void askToLogout(){new MaterialAlertDialogBuilder(this).setTitle(R.string.dialog_logout_title).setPositiveButton(R.string.dialog_logout_yes,(d,w)->{Role.clear(this);BookingStore.logout();Intent i=new Intent(this,LoginActivity.class);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);startActivity(i);finish();}).setNegativeButton(R.string.dialog_keep,null).show();}
}