/*
 * Copyright (c) 2025 Abdoul OSSENI
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.simplerestlike;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.FormBody;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class RestClient {

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private static final OkHttpClient httpClient;

    static {
        httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(45, TimeUnit.SECONDS)
                .writeTimeout(45, TimeUnit.SECONDS)
                .build();
    }

    private final List<Header> headers = new ArrayList<>();
    private final List<Param> params = new ArrayList<>();
    private final String url;
    private String jsonBody;
    private String response = "";
    private int responseCode = -1;

    private static class Header {
        final String name, value;
        Header(String name, String value) {
            this.name = name;
            this.value = value;
        }
    }

    private static class Param {
        final String name, value;
        Param(String name, String value) {
            this.name = name;
            this.value = value;
        }
    }

    public RestClient(String url) {
        this.url = url;
    }

    public void addHeader(String name, String value) {
        headers.add(new Header(name, value));
    }

    public void addParam(String name, String value) {
        params.add(new Param(name, value));
    }

    public void execute(RequestMethod method) throws IOException {
        boolean includeParamsInUrl = (method == RequestMethod.GET || method == RequestMethod.DELETE);
        String urlForError = buildUrl(includeParamsInUrl);

        try {
            Request request = buildRequest(method);
            try (Response response = httpClient.newCall(request).execute()) {
                this.responseCode = response.code();
                if (response.body() != null) {
                    if (response.body().contentLength() > 10 * 1024 * 1024) {
                        throw new IOException("Response too large");
                    }
                    this.response = response.body().string();
                } else {
                    this.response = "";
                }
            }
        } catch (IOException e) {
            throw new IOException("Request failed: " + method + " " + urlForError, e);
        }
    }


    private Request buildRequest(RequestMethod method) {
        boolean includeParamsInUrl = (method == RequestMethod.GET || method == RequestMethod.DELETE);
        Request.Builder builder = new Request.Builder().url(buildUrl(includeParamsInUrl));

        for (Header h : headers) {
            builder.addHeader(h.name, h.value);
        }

        if (method == RequestMethod.POST || method == RequestMethod.PUT || method == RequestMethod.PATCH) {
            builder.method(method.name(), buildRequestBody());
        } else if (method == RequestMethod.DELETE) {
            builder.delete();
        }
        // GET: par défaut

        return builder.build();
    }

    private String encodeParam(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
        } catch (Exception e) {
            throw new RuntimeException("UTF-8 encoding failed", e);
        }
    }

    private String buildUrl(boolean includeParams) {
        if (!includeParams || params.isEmpty()) return url;

        StringBuilder sb = new StringBuilder(url);
        if (!url.contains("?")) sb.append("?");
        else if (!url.endsWith("?") && !url.endsWith("&")) sb.append("&");

        for (int i = 0; i < params.size(); i++) {
            if (i > 0) sb.append("&");
            Param p = params.get(i);
            sb.append(p.name).append("=").append(encodeParam(p.value));
        }
        return sb.toString();
    }

    private RequestBody buildRequestBody() {
        if (jsonBody != null) {
            return RequestBody.create(jsonBody, JSON);
        } else if (!params.isEmpty()) {
            FormBody.Builder form = new FormBody.Builder(StandardCharsets.UTF_8);
            for (Param p : params) form.add(p.name, p.value);
            return form.build();
        } else {
            return RequestBody.create("", null);
        }
    }

    // --- Getters ---
    public String getResponse() { return response; }
    public int getResponseCode() { return responseCode; }
    public void setJsonBody(String jsonBody) { this.jsonBody = jsonBody; }

    public enum RequestMethod {
        GET, POST, PUT, PATCH, DELETE
    }
}