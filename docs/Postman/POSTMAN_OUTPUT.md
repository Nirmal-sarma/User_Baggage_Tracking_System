# Postman API Output Documentation

- **Base URL:** `http://localhost:8081`
- **Database:** PostgreSQL (`Baggage_db`)
- **Tool:** Postman (header `Content-Type: application/json` for `POST`/`PATCH` requests)

---

## 1. Register a User
- **Request:** `POST /api/v1/users`
- **Body:**
  ```json
  {
    "firstName": "Nirmalendu",
    "lastName": "Sarma",
    "email": "nirmalendu.sarma@gmail.com"
  }
  ```
- **Response:** `201 Created`
  ```json
  {
    "userId": "USR-12345678",
    "firstName": "Nirmalendu",
    "lastName": "Sarma",
    "email": "nirmalendu.sarma@gmail.com"
  }
  ```

<img width="1000" height="700" alt="01_register_user png" src="https://github.com/user-attachments/assets/5e2f97a1-5ff8-47ac-9e92-7981aae3a2f7" />


---

## 2. Check In Baggage
- **Request:** `POST /api/v1/baggage`
- **Body:**
  ```json
  {
    "userId": "USR-12345678",
    "location": "Check-in Counter 3"
  }
  ```
- **Response:** `201 Created`
  ```json
  {
    "claimId": "BAG-AAA11111",
    "location": "Check-in Counter 3",
    "status": "CHECKED_IN",
    "userId": "USR-12345678"
  }
  ```

<img width="1000" height="700" alt="02_checkin_baggage png" src="https://github.com/user-attachments/assets/3146990d-566a-44ec-9cee-fab1ebce244c" />


---

## 3. Get All Baggage for a User
- **Request:** `GET /api/v1/users/USR-12345678/baggage`
- **Response:** `200 OK`
  ```json
  [
    {
      "claimId": "BAG-AAA11111",
      "location": "Check-in Counter 3",
      "status": "CHECKED_IN",
      "userId": "USR-12345678"
    }
  ]
  ```

---

## 4. Search & Filter Baggage (Paginated)
- **Request:** `GET /api/v1/baggage?status=CHECKED_IN&location=Counter&page=0&size=10`
- **Response:** `200 OK`
  ```json
  {
    "content": [
      {
        "claimId": "BAG-AAA11111",
        "location": "Check-in Counter 3",
        "status": "CHECKED_IN",
        "userId": "USR-12345678"
      }
    ],
    "totalElements": 1,
    "totalPages": 1,
    "size": 10,
    "number": 0
  }
  ```

<img width="1000" height="700" alt="03_filter_baggage png" src="https://github.com/user-attachments/assets/ef83bfde-a4b0-4eab-a60e-65d5d0c67165" />


---

## 5. Update Baggage Status
- **Request:** `PATCH /api/v1/baggage/BAG-AAA11111/status`
- **Body:**
  ```json
  {
    "status": "IN_TRANSIT"
  }
  ```
- **Response:** `200 OK`
  ```json
  {
    "claimId": "BAG-AAA11111",
    "location": "Check-in Counter 3",
    "status": "IN_TRANSIT",
    "userId": "USR-12345678"
  }
  ```

<img width="1000" height="700" alt="04_update_status png" src="https://github.com/user-attachments/assets/1b9d6710-b175-4fe0-be88-4c216a80d7ff" />


---

## 6. Update Baggage Location
- **Request:** `PATCH /api/v1/baggage/BAG-AAA11111/location`
- **Body:**
  ```json
  {
    "location": "Terminal 2"
  }
  ```
- **Response:** `200 OK`
  ```json
  {
    "claimId": "BAG-AAA11111",
    "location": "Terminal 2",
    "status": "IN_TRANSIT",
    "userId": "USR-12345678"
  }
  ```

---

## 7. View Status Summary
- **Request:** `GET /api/v1/baggage/summary`
- **Response:** `200 OK`
  ```json
  {
    "IN_TRANSIT": 1
  }
  ```

<img width="1000" height="700" alt="05_status_summary png" src="https://github.com/user-attachments/assets/580d6cad-970b-4447-8943-a03f232d76c8" />


---

## 8. Claim / Delete Baggage
- **Request:** `DELETE /api/v1/baggage/BAG-AAA11111`
- **Response:** `204 No Content` *(empty response body)*

<img width="1000" height="700" alt="06_claim_baggage png" src="https://github.com/user-attachments/assets/9bb44890-eef4-44eb-8f7c-8bcf972dc655" />


---

## 9. Error Handling Examples

### Invalid Input (`400 Bad Request`)
- **Request:** `POST /api/v1/users` with `{"firstName": "", "lastName": "Sarma", "email": "bad-email"}`
- **Response:** `400 Bad Request`
  ```json
  {
    "status": 400,
    "error": "Bad Request",
    "message": "Validation failed",
    "path": "/api/v1/users",
    "fieldErrors": {
      "firstName": "First name is required",
      "email": "Invalid email format"
    }
  }
  ```

### Baggage Not Found (`404 Not Found`)
- **Request:** `GET /api/v1/baggage/BAG-INVALID`
- **Response:** `404 Not Found`
  ```json
  {
    "status": 404,
    "error": "Not Found",
    "message": "Baggage not found: BAG-INVALID",
    "path": "/api/v1/baggage/BAG-INVALID",
    "fieldErrors": {}
  }
  ```

### Duplicate Email (`409 Conflict`)
- **Request:** `POST /api/v1/users` with an already registered email
- **Response:** `409 Conflict`
  ```json
  {
    "status": 409,
    "error": "Conflict",
    "message": "Email already registered: nirmalendu.sarma@gmail.com",
    "path": "/api/v1/users",
    "fieldErrors": {}
  }
  ```
### Adding the screenshot for Baggage_db
USER TABLE
<img width="1000" height="700" alt="image" src="https://github.com/user-attachments/assets/df8dbbe3-5de7-46e0-9420-f441d2397c27" />

BAGGAGE TABLE
<img width="1000" height="700" alt="image" src="https://github.com/user-attachments/assets/5aa394a0-a27f-4349-a46b-01a87ac44b9b" />

