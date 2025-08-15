<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title>Recommended Songs</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>
    <div class="container">
        <h1>🎶 Recommended Songs</h1>
        <p class="subtitle">Based on your mood, here are some Spotify picks:</p>
        
        <div>
            <%= request.getAttribute("songs") %>
        </div>

        <br>
        <a href="index.html" style="color: white; text-decoration: underline;">⬅ Back</a>
    </div>
</body>
</html>
