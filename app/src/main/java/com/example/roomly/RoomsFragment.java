package com.example.roomly;
import android.app.Activity;import android.content.Intent;import android.os.Bundle;import android.view.*;import android.widget.*;import androidx.activity.result.ActivityResultLauncher;import androidx.activity.result.contract.ActivityResultContracts;import androidx.annotation.*;import androidx.fragment.app.Fragment;import androidx.recyclerview.widget.*;import java.util.*;
public class RoomsFragment extends Fragment {
 private String selectedDate="2026-12-20",selectedTime="10:00";private RoomAdapter adapter;private TextView txtEmpty;private RoomlyDb db;
 private final ActivityResultLauncher<Intent> launcher=registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),r->{if(r.getResultCode()==Activity.RESULT_OK)getParentFragmentManager().setFragmentResult("requestSent",new Bundle());});
 @Nullable @Override public View onCreateView(@NonNull LayoutInflater i,@Nullable ViewGroup c,@Nullable Bundle b){View v=i.inflate(R.layout.fragment_rooms,c,false);db=RoomlyDb.get(requireContext());AutoCompleteTextView date=v.findViewById(R.id.dropDate),time=v.findViewById(R.id.dropTime);RecyclerView list=v.findViewById(R.id.listRooms);txtEmpty=v.findViewById(R.id.txtEmpty);
  String[] dates={"2026-12-20","2026-12-21","2026-12-22","2026-12-23"};String[] times={"09:00","10:00","11:00","12:00","13:00","14:00","15:00","16:00"};
  date.setAdapter(new ArrayAdapter<>(requireContext(),android.R.layout.simple_list_item_1,dates));time.setAdapter(new ArrayAdapter<>(requireContext(),android.R.layout.simple_list_item_1,times));date.setText(selectedDate,false);time.setText(selectedTime,false);
  date.setOnItemClickListener((p,x,pos,id)->{selectedDate=dates[pos];refresh();});time.setOnItemClickListener((p,x,pos,id)->{selectedTime=times[pos];refresh();});
  adapter=new RoomAdapter(this::request);list.setLayoutManager(new GridLayoutManager(requireContext(),getResources().getInteger(R.integer.list_columns)));list.setAdapter(adapter);refresh();return v;
 }
 private void refresh(){List<String> free=db.available(selectedDate,selectedTime,addHour(selectedTime));adapter.setRooms(new ArrayList<>(free));txtEmpty.setVisibility(free.isEmpty()?View.VISIBLE:View.GONE);}
 private String addHour(String t){int h=Integer.parseInt(t.substring(0,2))+1;return String.format(Locale.UK,"%02d:%s",h,t.substring(3));}
 private void request(String room){Intent x=new Intent(requireContext(),RequestActivity.class);x.putExtra(RequestActivity.EXTRA_ROOM,room);x.putExtra(RequestActivity.EXTRA_DATE,selectedDate);x.putExtra(RequestActivity.EXTRA_TIME,selectedTime);launcher.launch(x);}
}