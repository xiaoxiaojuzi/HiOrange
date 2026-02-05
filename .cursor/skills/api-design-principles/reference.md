# REST API Best Practices (Reference)

## URL Structure

### Resource Naming

- **Good**: Plural nouns — `GET /api/users`, `GET /api/orders`
- **Bad**: Verbs or singular — `GET /api/getUser`, `POST /api/createOrder`

### Nested Resources

- Prefer shallow nesting: `GET /api/users/{id}/orders`, `GET /api/orders/{id}`
- Avoid deep nesting; flatten when possible: `GET /api/order-items/{id}/reviews`

## HTTP Methods and Status Codes

| Method | Use | Success |
|--------|-----|--------|
| GET | Retrieve | 200 OK, 404 Not Found |
| POST | Create | 201 Created, `Location` header, 422 validation |
| PUT | Replace entire resource | 200 OK, 404 |
| PATCH | Partial update | 200 OK, 404 |
| DELETE | Remove | 204 No Content, 404, 409 Conflict |

## Filtering, Sorting, Pagination

- **Filtering**: `?status=active`, `?role=admin&status=active`
- **Sorting**: `?sort=created_at`, `?sort=-created_at`, `?sort=name,created_at`
- **Search**: `?search=john` or `?q=john`
- **Fields**: `?fields=id,name,email` (sparse fieldsets)

**Pagination**

- Offset: `?page=2&page_size=20` → response: `items`, `page`, `page_size`, `total`, `pages`
- Cursor: `?limit=20&cursor=...` → `items`, `next_cursor`, `has_more`
- Optional: `Link` header with `rel="next"`, `rel="prev"`, `rel="first"`, `rel="last"`

## Versioning

- **URL** (recommended): `/api/v1/users`, `/api/v2/users`
- **Header**: `Accept: application/vnd.api+json; version=2`
- **Query**: `?version=2`

## Rate Limiting

- Response headers: `X-RateLimit-Limit`, `X-RateLimit-Remaining`, `X-RateLimit-Reset`
- When limited: `429 Too Many Requests`, `Retry-After: 3600`

## Auth

- Bearer: `Authorization: Bearer <token>` — 401 invalid/missing, 403 insufficient permissions
- API key: `X-API-Key: <key>`

## Error Response Format

Use a consistent structure:

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Request validation failed",
    "details": [{ "field": "email", "message": "...", "value": "..." }],
    "timestamp": "2025-10-16T12:00:00Z",
    "path": "/api/users"
  }
}
```

**Status code guidelines**: 200 GET/PATCH/PUT, 201 POST, 204 DELETE, 400 malformed, 401 auth, 403 forbidden, 404 not found, 409 conflict, 422 validation, 429 rate limit, 500/503 server.

## Caching

- `Cache-Control: public, max-age=3600` or `no-cache, no-store, must-revalidate`
- Conditional: `ETag` / `If-None-Match` → 304 Not Modified

## Idempotency

- `POST` with `Idempotency-Key: unique-key-123`; on duplicate return 200 with cached response.

## Health Endpoints

- `GET /health`: `{ "status": "healthy", "version", "timestamp" }`
- Optional `GET /health/detailed`: include database, Redis, external API checks.
