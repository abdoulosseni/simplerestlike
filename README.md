# SimpleRestClient

A lightweight, robust, and secure HTTP client for Android, built on OkHttp.

## ✨ Features
- Supports GET, POST, PUT, PATCH, DELETE
- Params in URL (GET/DELETE) or body (POST/PUT/PATCH)
- Response size limit (10 MB)
- Global-ready

## 🚀 Usage

```java
import com.simplerestlike.RestClient.RequestMethod;
import com.simplerestlike.RestClient;

RestClient client = new RestClient("https://api.example.com/login");
client.addParam("email", "user@example.com");
client.addParam("password", "secret");
client.execute(RestClient.RequestMethod.POST);

if (client.getResponseCode() == 200) {
    String response = client.getResponse();
    // handle response
}
```

## 📦 Dependency
Add to your build.gradle: 
```java
implementation("com.squareup.okhttp3:okhttp:4.12.0")
```