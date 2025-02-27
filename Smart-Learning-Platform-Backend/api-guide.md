# API Documentation - AI Learning Platform

## Courses API

### 1. Get All Courses
**Endpoint:** `GET /api/courses`

**Response:**
```json
[
  {
    "id": "4cefe053-5c8b-4456-b069-e33ab51609b2",
    "title": "AI Basics",
    "description": "Introduction to AI concepts",
    "content": "This course covers basic AI topics...",
    "level": "Beginner",
    "createdByAI": true
  },
  {
    "id": "686f44e9-bd3c-427b-8e8b-c2a92a73046d",
    "title": "ML Basics",
    "description": "Introduction to ML concepts",
    "content": "This course covers basic ML topics...",
    "level": "Advanced",
    "createdByAI": false
  }
]
```

### 2. Create a New Course
**Endpoint:** `POST /api/courses`

**Request Body:**
```json
{
  "title": "AI Basics",
  "description": "Introduction to AI concepts",
  "content": "This course covers basic AI topics...",
  "level": "Beginner",
  "createdByAI": false
}
```

### 3. Update a Course
**Endpoint:** `PUT /api/courses/{id}`

**Request Body:**
```json
{
  "title": "Updated AI Basics",
  "description": "Updated introduction to AI concepts",
  "content": "Updated course content...",
  "level": "Intermediate",
  "createdByAI": true
}
```

### 4. Delete a Course
**Endpoint:** `DELETE /api/courses/{id}`

---
## Quizzes API

### 1. Get All Quizzes
**Endpoint:** `GET /api/quizzes`

**Response:**
```json
[
  {
    "id": "f8e24fed-1712-4238-bdd5-22941316d100",
    "title": "AI Basics Quiz",
    "courseId": "4cefe053-5c8b-4456-b069-e33ab51609b2",
    "difficulty": "Easy"
  }
]
```

### 2. Create a Quiz
**Endpoint:** `POST /api/quizzes`

**Request Body:**
```json
{
  "title": "AI Basics Quiz",
  "courseId": "4cefe053-5c8b-4456-b069-e33ab51609b2",
  "difficulty": "Easy"
}
```

### 3. Get a Quiz by ID
**Endpoint:** `GET /api/quizzes/{id}`

### 4. Delete a Quiz
**Endpoint:** `DELETE /api/quizzes/{id}`

---
## Questions API

### 1. Get Questions by Quiz ID
**Endpoint:** `GET /api/questions/{quizId}`

**Response:**
```json
[
  {
    "id": "3f3c84ef-fcd9-4815-ab2d-a4deb481b6aa",
    "quiz": {
      "id": "f8e24fed-1712-4238-bdd5-22941316d100",
      "title": "AI Basics Quiz",
      "courseId": "4cefe053-5c8b-4456-b069-e33ab51609b2",
      "difficulty": "Easy"
    },
    "questionText": "What is AI?",
    "option1": "Artificial Intelligence",
    "option2": "Automated Input",
    "option3": "Analytical Interpretation",
    "option4": "None of the above",
    "correctAnswer": "Artificial Intelligence"
  }
]
```

### 2. Create a Question
**Endpoint:** `POST /api/questions`

**Request Body:**
```json
{
  "quizId": "f8e24fed-1712-4238-bdd5-22941316d100",
  "questionText": "What is AI?",
  "option1": "Artificial Intelligence",
  "option2": "Automated Input",
  "option3": "Advanced Information",
  "option4": "None of the above",
  "correctAnswer": "Artificial Intelligence"
}
```

### 3. Delete a Question
**Endpoint:** `DELETE /api/questions/{id}`

