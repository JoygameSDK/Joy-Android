# Joy-SDK Integration Documentation

[![N|Solid](logo.png)](https://Joy-SDK#)

[![Build Status](https://travis-ci.org/joemccann/dillinger.svg?branch=master)](https://Joy-SDK#)

## Table of Contents

- [Features](#features)
- [Tech](#tech)
- [Installation](#installation)
    - [1. Add JoySDK & Implement Dependencies](#1-add-joysdk--implement-dependencies)
    - [2. Update Your AndroidManifest.xml](#2-update-your-androidmanifestxml)
    - [3. Update strings.xml Configuration](#3-update-stringsxml-configuration)
- [Development](#development)
  - [1. Initialize Joy-SDK](#1-initialize-joy-sdk)
  - [2. Authentication](#2-authentication)
    - [Login Interface](#login-interface)
    - [Login Callback](#login-callback)
    - [Authentication Callback Attributes](#authentication-callback-attributes)
    - [Verify user from JoyGames System](#verify-user-from-joygames-system)
    - [Phone Number Verification (foneVerify)](#phone-number-verification-foneverify)
    - [Maintenance](#maintenance)
  - [3. Payment Interface](#3-payment-interface)
  - [4. Tracking Interface](#4-tracking-interface)
- [Important Information](#important-information)

## Features

- Account Management
- Google Billing Payment
- Tracking via Appsflyer
- Receive Crashlytics Notifications
- Push Notifications via Firebase

## Tech

- Java JDK 17+
- Gradle Version 8.13+
- Android Gradle Plugin Version 8.13.0+ (project đang dùng 8.13.2)
- android minSdk 24
- android targetSdk 36
- billing >= 9.1.0

**Target API level requirements for Google Play apps**

```
Starting August 31, 2026:

New apps and app updates must target Android 16 (API level 36) or higher to be submitted to Google Play; except for Wear OS, and Android Automotive OS apps, which must target Android 15 (API level 35) or higher, and Android TV and Android XR apps, which must target Android 14 (API level 34) or higher.

https://support.google.com/googleplay/android-developer/answer/11926878?hl=en-419

```

## Installation
### **1. Add JoySDK & Implement Dependencies**
1. Copy joysdk_x.x.x.aar to Android project's libs directory
2. Copy nauth_services.json to Android project's assets directory
3. Copy google-services.json to Android project's directory

File configurations: Will be provided by the Operations team.

```sh
    ../app/libs/joysdk_x.x.x.aar
    ../app/google-services.json
    ../../assets/nauth-services.json
```
Root-level (project-level) Gradle file <project>/build.gradle

```gradle
dependencies {
        classpath 'com.android.tools.build:gradle:8.4.2'
        classpath 'com.google.gms:google-services:4.3.3'
        classpath 'com.google.firebase:firebase-crashlytics-gradle:2.9.0'
        //...
    }
```

Module (app-level) Gradle file <project>/<app-module>/build.gradle

```gradle
repositories {
    flatDir {
        dirs 'libs'
    }
}
dependencies {
    implementation(name: 'joysdk_x.x.x', ext: 'aar') //x.x.x is the version
    implementation 'com.google.android.gms:play-services-auth:21.6.0'
    implementation 'com.facebook.android:facebook-android-sdk:latest.release'
    implementation 'com.android.billingclient:billing:9.1.0'
    implementation 'com.google.guava:guava:33.6.0-android'
    // http request
    implementation 'com.squareup.okhttp3:okhttp:5.4.0'
    //appsflyer
    implementation 'com.appsflyer:af-android-sdk:6.18.1'
    implementation 'com.android.installreferrer:installreferrer:2.2'
    //firebase
    implementation(platform("com.google.firebase:firebase-bom:34.15.0"))
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-messaging")
    implementation("com.google.firebase:firebase-crashlytics")

    implementation 'androidx.browser:browser:1.8.0'
    // extensions library for Play In-App Review:
    implementation 'androidx.webkit:webkit:1.12.1'
    implementation 'com.google.android.play:review:2.0.2'
    //...
}
```
### **2. Update Your AndroidManifest.xml**
Modify the AndroidManifest file: AndroidManifest.xml

```xml
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.INTERNET"/>
<uses-permission android:name="com.google.android.gms.permission.AD_ID" />
<uses-permission android:name="com.android.vending.BILLING" />


<service android:name="com.joysdk.libs.ntracking.NFirebaseMessagingService"
    android:exported="false">
    <intent-filter>
        <action android:name="com.google.firebase.MESSAGING_EVENT" />
    </intent-filter>
</service>

<receiver android:name="com.appsflyer.MultipleInstallBroadcastReceiver" android:exported="true">
<intent-filter>
    <action android:name="com.android.vending.INSTALL_REFERRER" />
</intent-filter>
</receiver><activity android:name="com.joysdk.libs.auth.GoogleManager$SignInActivity"
android:screenOrientation="fullSensor" tools:ignore="Instantiatable">
</activity><activity android:name="com.joysdk.libs.auth.FacebookManager$SignInActivity"
android:screenOrientation="fullSensor" tools:ignore="Instantiatable">
</activity><meta-data android:name="com.facebook.sdk.ApplicationId"
android:value="@string/facebook_app_id" /><meta-data android:name="com.facebook.sdk.ClientToken"
android:value="@string/facebook_client_token" />

<activity android:name="com.facebook.FacebookActivity"
android:configChanges=
    "keyboard|keyboardHidden|screenLayout|screenSize|orientation"
android:label="@string/app_name" />

<activity
android:name="com.facebook.CustomTabActivity"
android:exported="true">
    <intent-filter>
        <action android:name="android.intent.action.VIEW" />
        <category android:name="android.intent.category.DEFAULT" />
        <category android:name="android.intent.category.BROWSABLE" />
        <data android:scheme="@string/fb_login_protocol_scheme" />
    </intent-filter>
</activity>
<service android:name="com.joysdk.libs.ntracking.NFirebaseMessagingService"
android:exported="false">
    <intent-filter>
        <action android:name="com.google.firebase.MESSAGING_EVENT" />
    </intent-filter>
</service>
<receiver android:name="com.appsflyer.SingleInstallBroadcastReceiver"
android:exported="true">
    <intent-filter>
        <action android:name="com.android.vending.INSTALL_REFERRER" />
    </intent-filter>
</receiver>
```

### **3. Update strings.xml Configuration**
To properly configure Facebook Login and JoySDK, update your res/values/strings.xml with the correct Facebook App ID and Client Token.

<b>Replace fb-app-id and fb-app-token with actual values:</b>
```xml
<resources>
    <string name="app_name">SDKLab_demo</string>

    <!-- Facebook App ID (Required for Facebook Login) -->
    <string name="facebook_app_id" ranslatable="false">FACEBOOK_APP_ID</string>

    <!-- Facebook Login Protocol Scheme -->
    <string name="facebook_app_scheme" translatable="false">fbFACEBOOK_APP_ID</string>
    <string name="fb_login_protocol_scheme" translatable="false">fbFACEBOOK_APP_ID</string>

    <!-- Facebook Client Token (Required for API Calls) -->
    <string name="facebook_client_token" translatable="false">FACEBOOK_CLIENT_TOKEN</string>
</resources>

```
#### **Important Notes:**
- Replace `YOUR_FACEBOOK_APP_ID` with your **actual** Facebook App ID.
- Replace `YOUR_FACEBOOK_CLIENT_TOKEN` with your **actual** Facebook Client Token.
- The `facebook_app_scheme` and `fb_login_protocol_scheme` should follow **`fb<fb-app-id>`** format.

## **Development**

```mermaid
graph TD;
    A(Start) --> B["Initialize SDK<br>initSdk()"]
    B --> C["Show Sign-in UI<br>showSignIn()"]
    C --> D{"Receive Callback:<br>UserListener"}
    D -- "Success: onSignInInfo()" --> E[Login Successful]
    D -- "Failure: onFail()" --> F[Login Failed]
    E -- "Logout: onSignOut()" --> H["Logged Out<br>(clear user session)"]
    H --> C
    F --> G(End)
```

### **1. Initialize Joy-SDK**


This method initializes the SDK by setting up the necessary configurations for the application. It:
- Initializes internal SDK components.
- Ensures the SDK is ready before calling any other functions.
- Should be called **once** when the app starts.

```java
JoySDK.getInstance().initSdk(mainActivity);
```

### **2. Authentication**
#### **Login Interface**

This method displays the SDK's built-in sign-in interface. It:
- Launches a login UI for the user to authenticate.
- Supports different login methods such as Google, Facebook, or guest login.
- Calls the `UserListener` callback to return authentication results.
- Should be used when the user needs to log in.

```java
JoySDK.getInstance().showSignIn(mActivity, userListener);
```

#### 🔧 Using `AppCompatActivity` Instead of `Activity`

To ensure full compatibility with **AndroidX**, it's recommended to use `AppCompatActivity` rather than the base `Activity` class.

Many legacy APIs have been migrated to AndroidX, and `AppCompatActivity` provides enhanced support for:

- Material Components
- Fragment & ViewModel
- Lifecycle-aware components
- Better backward compatibility

**Example:**

```java
public class MainActivity extends AppCompatActivity {
    // ...
}
```
#### 📲 **Handling onActivityResult for Social Deeplinks**

The onActivityResult method is essential for handling login results from Facebook and Google.

After the user authenticates, the login provider returns data (e.g., tokens, deeplinks) via this callback. To ensure your SDK (e.g., JoySDK) can handle this properly, forward the result in your MainActivity.

```java
public class MainActivity extends AppCompatActivity {
    //...
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        JoySDK.getInstance().onActivityResult(requestCode, resultCode, data);
    }
    //...
}
```
> ⚠️ Place this method in **`MainActivity`** (or the **host activity that initiated the login intent**) to ensure **proper result delivery to the SDK**.


#### **Login Callback**

```java
UserListener userListener = new UserListener() {
    @Override
    public void onSignInInfo(String userId, String username, String name, String accessToken) {
        // Use userId to authenticate game login
        // Use accessToken to verify login via API
        gameVerifyUserLogin(accessToken);
    }
    @Override
    public void onSignOut() { }
    @Override
    public void onFail(int code, String message) { }
};
```

#### **Authentication Callback Attributes**

| Key          | Description                                                       |
|-------------|-------------------------------------------------------------------|
| `status`  | A status value of 0 indicates a successful request.                    |
| `data`.`id`    | Unique identifier for the user, used to log in to the game       |
#### **Verify user from JoyGames System**

Endpoint:
```sh
GET https://sdkapi.joygames.vn/internal/users/me
```
#### **Authorization:** choose either header or query string
- **Header:** `Authorization: ${accessToken}`
- **Query:** `authorization=${accessToken}`
#### **Example Implementation (cURL):**

Using **Header Authentication**:
```sh
curl -X GET "https://sdkapi.joygames.vn/internal/users/me" \
     -H "Authorization: ${accessToken}"
```

Using **Query String Authentication**:
```sh
curl -X GET "https://sdkapi.joygames.vn/internal/users/me?authorization=${accessToken}"
```

This method allows the user to **logout accounts** without restarting the app.

#### **logout Account Interface**

If the game needs to reload the Activity, call:
```java
JoySDK.getInstance().logout();
// This command only logs out of the SDK and sends a callback to the game. It does not perform any actions related to displaying UI.
```
If the game does not reload the Activity, call:
```java
JoySDK.getInstance().logout(MainActivity.this);
// This command logs out of the SDK, sends a callback to the game, and then displays the login form again using the provided Activity.
```

#### **Phone Number Verification (foneVerify)**

Triggers the mandatory phone number verification flow required by national regulations.

- Verification is **required** by the game but runs **non-blocking** in the background.
- The game continues processing other tasks regardless of the user's current verification status — no need to await the result.
- Once the user successfully completes verification, the SDK automatically fires the `onOpen` callback.

> 📌 **When to call:** Invoke immediately after SDK initialization or after a successful login.

```java
JoySDK.dialog().foneVerify(MainActivity.this, new MaintenanceListener() {
    @Override
    public void onOpen() {
        // Called when the user has successfully verified their phone number.
        // This callback can be left as a no-op if no further action is required.
        Log.d("MainActivity", "User phone verification completed.");
    }
});
```

#### **Maintenance**

Checks server availability before allowing the user to enter the game.

- This call is **blocking**: if the server is under maintenance, the SDK displays a maintenance notice and prevents the user from proceeding.
- `onOpen` is only triggered when the server is confirmed open, signaling the game to proceed with the enter-game flow.

> 📌 **When to call:** Invoke when the user taps the "Enter Game" button after selecting a server.

```java
JoySDK.dialog().maintenance(MainActivity.this, new MaintenanceListener() {
    @Override
    public void onOpen() {
        // Server is open and accessible — proceed with the enter-game logic here.
        SdkUtils.showAlertMessage(MainActivity.this, "Successfully entered the game.");
    }
});
```

## **3. Payment Interface**
### 📌 Overview
The following code demonstrates how to initiate an **in-app purchase (IAP)** using **JoySDK**. This process involves creating a `ProductObject`, configuring its details, and calling the `payment` method.

---
```java
ProductObject productObject = new ProductObject();
productObject.productId = "";
productObject.productName = "";
productObject.orderId = "";
productObject.serverId = "";
productObject.roleId = "";
productObject.extraInfo = "";     
productObject.amount = "";

JoySDK.getInstance().payment(mActivity, productObject, new PaymentListener() {
    @Override
    public void onSuccess(String message) {}
    @Override
    public void onFail(String message) {    }
});
```

| Key           | Description                                       |
| ------------- | ------------------------------------------------- |
| `productId`   | Product ID as defined in Google Play Console      |
| `productName` | Name of the product                               |
| `orderId`     | **Unique transaction ID** generated by the game before initiating an in-app purchase (IAP)               |
| `serverId`    | Server ID, useful for games with multiple servers |
| `roleId`      | User's role or ID in the game                     |
| `extraInfo`   | Additional information, customized as needed      |

## **4. Tracking Interface**

```java
JoySDK.tracking()
```

| Function           | Description                                       |
| ------------- | ------------------------------------------------- |
| `createRole(String roleId)`   | Successful role creation      |
| `tutorialCompleted()` | Player completes the newbie tutorial                               |
| `purchargeCheckOut()`     | Click to trigger any in-game payment point               |
| `paid(PaidType* type)`    | When the player successfully deposits money |
| `levelUp(int levelNumber)`      | Player reaches level levelNumber                     |
| `vipLevelUp(int levelNumber)`      | Player reaches VIP level  levelNumber                    |
| `retention(int dayNumber)`      | Return on day dayNumber                    |
| `joinGuild()` | Join or create a guild                               |
| `stageComplete()` | Complete stage 1-10 (Stage 1): Default statge 1                               |
| `stageComplete(int stageNumber)` | Complete stage 1-10 (Stage stageNumber)                               |

#### **PaidType**
| PaidType           | Description                                       |
| ------------- | ------------------------------------------------- |
| `PaidType.FIRST`   | When the player successfully deposits money for the first time / or receives a gift package for the first time      |
| `PaidType.WEEK` | First purchase of a monthly card                               |
| `PaidType.MONTH`      | First purchase of a week card               |
| `PaidType.BATTLE_PASS`     | First purchase of a Battle Pass |

```java
try {
    // Example
    String roleId = "roleid_123";
    //create role
    JoySDK.tracking().createRole(roleId);
    //tutorial complete
    JoySDK.tracking().tutorialCompleted();
    //game call checkout
    JoySDK.tracking().purchargeCheckOut();
    //paid
    JoySDK.tracking().paid(PaidType.FIRST);
    JoySDK.tracking().paid(PaidType.WEEK);
    JoySDK.tracking().paid(PaidType.MONTH);
    JoySDK.tracking().paid(PaidType.BATTLE_PASS);
    //level up
    JoySDK.tracking().levelUp(10);
    JoySDK.tracking().levelUp(20);
    JoySDK.tracking().levelUp(30);
    //vip level up
    JoySDK.tracking().vipLevelUp(1);
    JoySDK.tracking().vipLevelUp(2);
    JoySDK.tracking().vipLevelUp(3);
    //retention day
    JoySDK.tracking().retention(1);
    JoySDK.tracking().retention(3);
    //join guild
    JoySDK.tracking().joinGuild();
    //stage complete
    JoySDK.tracking().stageComplete(); // default 1 day
    JoySDK.tracking().stageComplete(2); //2 day

    //custom tracking with event_name
    // Send a simple tracking event with only the event name
    JoySDK.tracking().trackingEvent("event_name");

    // Create a JSON object with additional information for tracking
    JSONObject j = new JSONObject();
    j.put("character", "CharacterName");  // Character name in the game
    j.put("server", "ServerID");          // Server ID for the character

    // Send a tracking event with the event name and additional JSON data
    JoySDK.tracking().trackingEvent("event_name", j);

} catch (Exception error) {
    // Log the error for debugging
    Log.e("Tracking Error", "An error occurred while sending tracking event: " + error.getMessage());
}
```
## **5. WebPage Interface**
```java
PageType.FB_FANPAGE
PageType.FB_GROUP
PageType.APP_PAGE
PageType.REVIEW
JoySDK.toPage(this, PageType.REVIEW, new PageListener() {
    @Override
    public void onCompleted() {

    }
});
```
## **Important Information**

- You need to create a Google App ID in the Google Cloud Console to enable Sign In with Google functionality.
- You need to create a `google-service.json` file in the Firebase Console dashboard for the app to use Push Notifications, Crashlytics, and Analytics. Note that data sent to Firebase Console may experience a delay of several hours.
- Products on the Google Play Store may require 24-48 hours to be marked as active and available for transactions.