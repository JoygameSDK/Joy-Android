package com.sdklab.demo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import com.joysdk.libs.UserLocalAuthorization;
import com.joysdk.model.entity.AuthUser;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

public class UserLocalAuthorizationTest {
    private UserLocalAuthorization userAuth;
    private Context mContext;
    @Before
    public void setUp() {
        userAuth = UserLocalAuthorization.getInstance();
        mContext = ApplicationProvider.getApplicationContext();
    }
    @Test
    public void testSaveUserToLocal() {
        AuthUser authUser = new AuthUser();
        authUser.userid = "1234567";
        authUser.username = "test---thaydoi@gmail.com";
        authUser.email = "test@gmail.com";
        authUser.name = "test@gmail.com";
        authUser.accessToken = "test@gmail.com accessToken";

//        userAuth.saveUserToLocal((Context) mContext, authUser); // Truyền null vì Context không cần thiết
//        userAuth.removeUser(mContext, "1234567");
        List<AuthUser> users = userAuth.loadUserFromLocal(mContext);
        assertFalse(users.isEmpty());
        for (AuthUser user : users) {
            System.out.println("UserID: " + user.userid);
            System.out.println("Username: " + user.username);
            System.out.println("Email: " + user.email);
            System.out.println("Name: " + user.name);
            System.out.println("AccessToken: " + user.accessToken);
            System.out.println("-------------------");
        }
        AuthUser onlyUser = userAuth.getUser(mContext, "1000000154");
        System.out.println("--------- onlyUser ----------");
        System.out.println("UserID: " + onlyUser.userid);
        System.out.println("Username: " + onlyUser.username);
        System.out.println("Email: " + onlyUser.email);
        System.out.println("Name: " + onlyUser.name);
        System.out.println("AccessToken: " + onlyUser.accessToken);
        System.out.println("-------------------");
    }

    @Test
    public void testLoadUserFromLocal_Empty() {
        List<AuthUser> users = userAuth.loadUserFromLocal(null);
        assertNotNull(users);
    }
}
