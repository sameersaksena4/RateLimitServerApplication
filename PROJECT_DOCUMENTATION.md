**********************************************************
Rate Limit Approach and Understanding
**********************************************************
Rate limiting is a mechanism to control the number of requests a client can make to an
API within a specific time window. This serves multiple purposes :

1. Resource Protection : Prevents overconsumption of server resources (CPU, memory, database connections)
2. Dos Prevention : Mitigates denial-of-service attacks.
3. Fair usage : Ensures fair distribution of resources among all clients.
4. Cost Management : Allows API providers to control costs associated with expensive operations.

This solution implements a "Sliding Window" algorithm for rate limiting

How It Works ?
1. Each request is recorded with its timestamp.
2. A time window (e.g. 60 seconds is maintained).
3. Only requests within the current window are counted.
4. As time progresses, older requests automatically fall out of the window.
5. If the count exceeds the limit, the request is rejected.

Example :
Limit : 10 requests per 60 seconds
Request at T=0s : Allowed(count = 1)
Request at T=10s : Allowed(count = 2)
...
Request at T=50s : Allowed(count = 10)
Request at T=51s : Rejected(count = 10, limit reached)
Request at T=61s : Allowed(count = 9, request at T=0s expired)

The rate limiter processes the following information :

1. User Identifier : Uniquely identifies the client making the request. Extracted from request headers,
tokens, or session.
2. API Path : The endpoint being accessed. Used to determine API-specific rate limits.
Combined with user ID for per-user-API tracking
3. Timestamp : The time when a request is made. Used to determine which requests
fall within the time window. Enables sliding window calculation.
4. Request Count : Number of requests in the current time window
5. Configuration data : Default limits and time windows, Per-API limits and time windows,
Per-user-API limits and windows. Priority Order : User-API-limit > API-specific limit > Default limit

**********************************************************
Data Storage Format and Approach
***********************************************************

Implementation : Redis Storage
Format : 
Redis Key : "ratelimit:userId:apiPath"
Redis Type : Sorted Set(ZSET)
Score : Timestamp (milliseconds)
Member : Timestamp as string
TTL : Window seconds + buffer

Implementation Details :
1. USes Redis sorted sets (ZSET) for efficient range queries
2. Each request timestamp is stored as both score and member
3. Automatic expiration using Redis TTL
4. Range queries to count requests in time window

Advantages :
1. Works across multiple application instances
2. Survives application restarts

Limitations:
1. Requires Redis infrastructure
2. Network latency

Alternatives considered : In-memory storage which uses a ConcurrentHashMap for thread-safe
operations. It has read and write locks for concurrent access. It is fast as there is no network
latency and simple to implement as there are no external dependencies unlike Redis.
Limitations :
1. Not suitable for distributed deployments
2. Data lost on application restart
3. Memory usage grows with number of unique user-API combinations

*****************************************************************
Assumptions
*****************************************************************
1. Assumes user ID can be extracted from requests
2. Assumes exact path matching(no pattern matching or regex)
3. Configuration is set at application restart
4. Storage failures are not handled, that is, it will allow requests even if storage is unavailable
5. Assumes expired entries are cleaned up periodically

*****************************************************************
Additional Parameters for Improved Accuracy
*****************************************************************
1. IP Address based Rate Limiting
2. API version based Rate Limiting
3. Geographic location or region based rate limiting
4. Request Weight/Cost

******************************************************************
Improvements
******************************************************************
1. Dynamic Configuration
2. Add Metrics and Monitoring
3. Support of multiple algorithms per API
4. Circuit breaker for Redis failures