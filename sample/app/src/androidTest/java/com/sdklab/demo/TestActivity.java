package com.sdklab.demo;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.joysdk.libs.UserLocalAuthorization;
import com.joysdk.model.entity.AuthUser;

import java.util.List;

public class TestActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView textView = new TextView(this);
        textView.setText("Testing...");

        UserLocalAuthorization userAuth = UserLocalAuthorization.getInstance();
        AuthUser authUser = new AuthUser();
        authUser.userid = "123456";
        authUser.username = "test@gmail.com";
        authUser.email = "test@gmail.com";
        authUser.name = "test@gmail.com";
        authUser.accessToken = "test@gmail.com accessToken";

        userAuth.saveUserToLocal(this, authUser);
        List<AuthUser> users = userAuth.loadUserFromLocal(this);
        for (AuthUser user : users) {
            System.out.println("UserID: " + user.userid);
            System.out.println("Username: " + user.username);
            System.out.println("Email: " + user.email);
            System.out.println("Name: " + user.name);
            System.out.println("AccessToken: " + user.accessToken);
            System.out.println("-------------------");
        }
        setContentView(textView);
    }
}
