# RateLimitServerApplication
This solution implements a "Sliding Window" algorithm for rate limiting

Requirements
1. Java 21
2. Maven 3.9
3. Redis 8.4

IntelliJ IDEA
1. Open project as a Maven project
2. Click on Maven icon in right taskbar and sync the Maven project
3. Run command mvn clean install on terminal
4. On successful build of the project, run RateLimiterApplication.java

Run the application and test with Postman or curl
# Test with User1
curl -H "X-User-Id: User1" http://localhost:8080/api/v1/developers
# Test with User2
curl -H "X-User-Id: User2" http://localhost:8080/api/v1/developers

When rate limiting is applied, the following headers are included in response :

'X-RateLimit-Limit' : The rate limit for the user-API combination
'X-RateLimit-Remaining' : Number of remaining requests in the current window
'X-RateLimit-Reset' : Timestamp when rate limit resets

When the rate limit is exceeded, the API returns:
Status Code : 429(Too many requests)

