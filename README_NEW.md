Here is everything for Postman. Start the app first.

1. Public hello

GET http://localhost:8080/api/public/hello
Authorization: No Auth
Expected: 200
json
{"message": "Anyone can see this"}

2. Register

POST http://localhost:8080/api/auth/register
Body → raw → JSON
json
{"username": "priya", "password": "secret1234"}

Expected: 201 with a token.

3. Login

POST http://localhost:8080/api/auth/login
Body → raw → JSON
json
{"username": "user", "password": "password123"}

For the admin account:

json
{"username": "admin", "password": "admin12345"}

Expected: 200

json
{
"token": "<your JWT>",
"tokenType": "Bearer",
"expiresInSeconds": 900
}

4. My profile

GET http://localhost:8080/api/user/me
Authorization → Bearer Token → paste the token
Expected: 200
json
{"username": "user", "authorities": ["ROLE_USER"]}

5. Admin dashboard

GET http://localhost:8080/api/admin/dashboard
Authorization → Bearer Token
With the admin token: 200. With the user token: 403.
json
{"message": "Welcome, admin"}
JWT details

A token has three parts separated by dots. Decoded, yours will look like this (times are examples).

Header:

json
{"alg": "HS256"}

Payload:

json
{"sub": "user", "iat": 1797500000, "exp": 1797500900}

sub is the username, iat is when the token was created and exp is when it expires, 900 seconds later. The third part is the signature, which the server checks using its secret key.

The role isn't stored in this token. The server looks it up from the username on each request.