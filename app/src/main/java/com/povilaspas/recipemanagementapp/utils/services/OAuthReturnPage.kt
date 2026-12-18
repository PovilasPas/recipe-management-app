package com.povilaspas.recipemanagementapp.utils.services

import com.example.recipemanagementapp.BuildConfig

// The browser link only brings the app forward. OAuth parameters stay on the loopback connection.
internal val oauthReturnPage = """
    <!doctype html>
    <html lang="en">
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Return to Recipe Management</title>
        <style>
            body { margin: 0; min-height: 100vh; display: grid; place-items: center;
                   background: #f3f7f4; color: #19372b; font: 1rem/1.5 system-ui, sans-serif; }
            main { text-align: center; padding: 1.5rem; max-width: 24rem; }
            h1 { font-size: 1.5rem; }
            a { display: inline-block; padding: .8rem 1.5rem; border-radius: 2rem;
                background: #226348; color: white; font-weight: 600; text-decoration: none; }
        </style>
    </head>
    <body>
        <main>
            <h1>Return to Recipe Management</h1>
            <p>If the app doesn't open automatically, tap below to check your OpenAI connection.</p>
            <a id="return-to-app" href="${BuildConfig.APPLICATION_ID}://oauth/return">Return to app</a>
        </main>
        <script>
            window.addEventListener("load", function () {
                document.getElementById("return-to-app").click();
            });
        </script>
    </body>
    </html>
""".trimIndent()
