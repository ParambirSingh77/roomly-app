package com.example.roomly;
import android.os.Bundle;import android.text.InputType;import android.view.ViewGroup;import android.widget.*;import androidx.appcompat.app.AppCompatActivity;import com.google.android.material.appbar.MaterialToolbar;import com.google.android.material.dialog.MaterialAlertDialogBuilder;import java.util.concurrent.Callable;import org.json.*;
/** Manager console for the exact COMP2000 user CRUD API. All HTTP calls use ApiExecutor. */
public class ApiManagementActivity extends AppCompatActivity {
 private android.content.SharedPreferences prefs;private EditText studentId;private TextView status;private final ApiExecutor executor=new ApiExecutor();private final Comp2000ApiClient api=new Comp2000ApiClient();
 @Override protected void onCreate(Bundle b){super.onCreate(b);if(!Role.isManager(this)){finish();return;}prefs=getSharedPreferences("roomly_api",0);
  LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(20,12,20,20);
  MaterialToolbar bar=new MaterialToolbar(this);bar.setTitle("COMP2000 API users");bar.setNavigationIcon(android.R.drawable.ic_media_previous);bar.setNavigationOnClickListener(v->finish());root.addView(bar);
  TextView intro=new TextView(this);intro.setText("Manage the coursework API user database. Network operations run in a background worker.");intro.setPadding(0,12,0,12);root.addView(intro);
  studentId=new EditText(this);studentId.setSingleLine(true);studentId.setHint("Your coursework student ID");studentId.setText(prefs.getString("student_id",""));root.addView(studentId);
  add(root,"Create student database",()->{String id=saveId();if(id!=null)run(()->api.createStudent(id),"Student database created.");});
  add(root,"Create user",()->{String id=saveId();if(id!=null)userForm(null);});
  add(root,"Read all users",()->{String id=saveId();if(id!=null)run(()->api.readAllUsers(id),"Users retrieved.");});
  add(root,"Read / update / delete a user",()->{String id=saveId();if(id!=null)userIdDialog(id);});
  status=new TextView(this);status.setPadding(0,18,0,0);status.setText("API status: ready");root.addView(status);
  setContentView(root);
 }
 private void add(LinearLayout root,String title,Runnable action){Button b=new Button(this);b.setText(title);root.addView(b,new LinearLayout.LayoutParams(-1,-2));b.setOnClickListener(v->action.run());}
 private String saveId(){String id=studentId.getText().toString().trim();if(id.isEmpty()){studentId.setError("Enter your student ID");return null;}prefs.edit().putString("student_id",id).apply();return id;}
 private void run(Callable<ApiResult<String>> task,String success){status.setText("Contacting coursework API…");executor.execute(()->task.call(),r->{if(isFinishing())return;if(r==null)status.setText("API request failed.");else if(!r.success)status.setText("API error ("+r.httpCode+"): "+r.message);else status.setText(success+" HTTP "+r.httpCode);});}
 private EditText field(String hint,int type){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setInputType(type);return e;}
 private void userForm(String userId){
  LinearLayout form=new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);EditText username=field("Username",InputType.TYPE_CLASS_TEXT);EditText password=field("Password",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);EditText first=field("First name",InputType.TYPE_CLASS_TEXT);EditText last=field("Last name",InputType.TYPE_CLASS_TEXT);EditText email=field("Email",InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);EditText contact=field("Contact number",InputType.TYPE_CLASS_PHONE);EditText type=field("User type (e.g. student / staff)",InputType.TYPE_CLASS_TEXT);
  form.addView(username);form.addView(password);form.addView(first);form.addView(last);form.addView(email);form.addView(contact);form.addView(type);
  if(userId!=null){username.setHint("Updated username");}
  new MaterialAlertDialogBuilder(this).setTitle(userId==null?"Create API user":"Update API user").setView(form).setNegativeButton("Cancel",null).setPositiveButton(userId==null?"Create":"Update",(d,w)->{String sid=saveId();if(sid==null)return;Comp2000ApiClient.User u=new Comp2000ApiClient.User(username.getText().toString().trim(),password.getText().toString(),first.getText().toString().trim(),last.getText().toString().trim(),email.getText().toString().trim(),contact.getText().toString().trim(),type.getText().toString().trim());if(userId==null)run(()->api.createUser(sid,u),"User created.");else run(()->api.updateUser(sid,userId,u),"User updated.");}).show();
 }
 private void userIdDialog(String sid){EditText id=field("API user_id (as supplied by API)",InputType.TYPE_CLASS_TEXT);new MaterialAlertDialogBuilder(this).setTitle("User record").setView(id).setNegativeButton("Cancel",null).setPositiveButton("Continue",(d,w)->{String uid=id.getText().toString().trim();if(uid.isEmpty()){status.setText("Enter the API user_id.");return;}String[] actions={"Read user","Update user","Delete user"};new MaterialAlertDialogBuilder(this).setTitle("Choose action").setItems(actions,(dialog,which)->{if(which==0)run(()->api.readUser(sid,uid),"User record retrieved. Check API response in status/logs.");else if(which==1)userForm(uid);else new MaterialAlertDialogBuilder(this).setTitle("Delete user?").setMessage("This permanently deletes API user "+uid+".").setNegativeButton("Keep",null).setPositiveButton("Delete",(x,y)->run(()->api.deleteUser(sid,uid),"User deleted.")).show();}).show();}).show();}
 @Override protected void onDestroy(){super.onDestroy();executor.shutdown();}
}