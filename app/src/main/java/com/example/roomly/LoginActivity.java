package com.example.roomly;
import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Role-aware entry point. API authentication is not available in the supplied API contract. */
public class LoginActivity extends AppCompatActivity {
 private TextInputLayout layoutUsername,layoutPassword; private TextInputEditText etUsername,etPassword; private MaterialButtonToggleGroup toggleRole;
 @Override protected void onCreate(Bundle b){super.onCreate(b);setContentView(R.layout.activity_login);
  layoutUsername=findViewById(R.id.layoutUsername);layoutPassword=findViewById(R.id.layoutPassword);etUsername=findViewById(R.id.etUsername);etPassword=findViewById(R.id.etPassword);toggleRole=findViewById(R.id.toggleRole);
  findViewById(R.id.btnLogin).setOnClickListener(v->tryLogin());
 }
 private void tryLogin(){
  layoutUsername.setError(null);layoutPassword.setError(null);String user=etUsername.getText()==null?"":etUsername.getText().toString().trim();String pass=etPassword.getText()==null?"":etPassword.getText().toString();
  boolean ok=true;if(user.isEmpty()){layoutUsername.setError("Enter your username");ok=false;}if(pass.isEmpty()){layoutPassword.setError("Enter your password");ok=false;}if(!ok)return;
  // The supplied COMP2000 API has user CRUD but no login/authentication endpoint.
  // This role selector is a coursework demonstration entry point, not production authentication.
  String role=toggleRole.getCheckedButtonId()==R.id.btnManager?"MANAGER":"EMPLOYEE";
  Role.save(this,user,role);BookingStore.setCurrentUser(user);
  Intent next=new Intent(this,"MANAGER".equals(role)?ManagerActivity.class:MainActivity.class);startActivity(next);finish();
 }
}