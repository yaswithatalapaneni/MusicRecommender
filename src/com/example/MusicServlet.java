package com.example;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStreamReader;
import java.io.BufferedReader;

public class MusicServlet extends HttpServlet {

    // Replace with your Spotify Client ID and Secret
    private static final String CLIENT_ID = "4decdf17d9c646b1ac225a17a1a7e994";
    private static final String CLIENT_SECRET = "25f2293f410348159d4450c5ef99efd4";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String mood = request.getParameter("mood");
        String token = getSpotifyToken();
        JSONArray tracks = searchSpotifyTracks(mood, token);

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<title>Recommended Songs</title>");
        out.println("<style>");
        out.println("body {font-family: 'Poppins', sans-serif; background: linear-gradient(135deg, #2a5298, #1e3c72); color: white; text-align: center; padding: 2rem;}");
        out.println(".grid {display: grid; grid-template-columns: repeat(auto-fit, minmax(250px, 1fr)); gap: 20px;}");
        out.println(".song-card {background: rgba(255,255,255,0.1); padding: 1rem; border-radius: 10px; box-shadow: 0 4px 10px rgba(0,0,0,0.3);}");
        out.println(".song-card img {width: 100%; border-radius: 8px;}");
        out.println(".song-card h3 {margin: 0.5rem 0;}");
        out.println("a {color: #ffd700; text-decoration: none; font-weight: bold;}");
        out.println("a:hover {text-decoration: underline;}");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<h1>🎧 Songs for mood: " + mood + "</h1>");
        out.println("<div class='grid'>");

        for (int i = 0; i < tracks.length(); i++) {
            JSONObject track = tracks.getJSONObject(i);
            String name = track.getString("name");
            String artist = track.getJSONArray("artists").getJSONObject(0).getString("name");
            String spotifyUrl = track.getJSONObject("external_urls").getString("spotify");
            String imageUrl = track.getJSONObject("album").getJSONArray("images").getJSONObject(0).getString("url");

            out.println("<div class='song-card'>");
            out.println("<img src='" + imageUrl + "' alt='Album Art'>");
            out.println("<h3>" + name + "</h3>");
            out.println("<p>" + artist + "</p>");
            out.println("<a href='" + spotifyUrl + "' target='_blank'>Listen on Spotify</a>");
            out.println("</div>");
        }

        out.println("</div>");
        out.println("<br><a href='index.html'>⬅ Back to Search</a>");
        out.println("</body></html>");
    }

    private String getSpotifyToken() throws IOException {
        String auth = CLIENT_ID + ":" + CLIENT_SECRET;
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));

        URL url = new URL("https://accounts.spotify.com/api/token");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Authorization", "Basic " + encodedAuth);
        conn.setDoOutput(true);

        String data = "grant_type=client_credentials";
        conn.getOutputStream().write(data.getBytes(StandardCharsets.UTF_8));

        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = in.readLine()) != null) response.append(line);
        in.close();

        JSONObject json = new JSONObject(response.toString());
        return json.getString("access_token");
    }

    private JSONArray searchSpotifyTracks(String query, String token) throws IOException {
        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
        URL url = new URL("https://api.spotify.com/v1/search?q=" + encodedQuery + "&type=track&limit=6");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Authorization", "Bearer " + token);

        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = in.readLine()) != null) response.append(line);
        in.close();

        JSONObject json = new JSONObject(response.toString());
        return json.getJSONObject("tracks").getJSONArray("items");
    }
}
