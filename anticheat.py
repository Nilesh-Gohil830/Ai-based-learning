import cv2
import numpy as np
import mediapipe as mp

# Initialize Mediapipe Face Mesh
mp_face_mesh = mp.solutions.face_mesh
face_mesh = mp_face_mesh.FaceMesh(refine_landmarks=True)  # Enable refined landmarks for better tracking

# Open webcam
cap = cv2.VideoCapture(0)  # 0 for default webcam

while cap.isOpened():
    ret, frame = cap.read()
    if not ret:
        break

    # Convert BGR to RGB (Mediapipe uses RGB)
    img_rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)

    # Detect face mesh
    mesh_results = face_mesh.process(img_rgb)

    if mesh_results.multi_face_landmarks:
        num_faces = len(mesh_results.multi_face_landmarks)

        # Check if multiple faces are detected
        if num_faces > 1:
            cv2.putText(frame, "⚠ Multiple faces detected! Possible cheating.", (50, 50),
                        cv2.FONT_HERSHEY_SIMPLEX, 0.7, (0, 0, 255), 2)
        else:
            for face_landmarks in mesh_results.multi_face_landmarks:
                h, w, _ = frame.shape  # Get frame dimensions

                # Eye landmarks
                left_eye_inner = face_landmarks.landmark[133]  # Inner corner of left eye
                left_eye_outer = face_landmarks.landmark[33]   # Outer corner of left eye
                left_pupil = face_landmarks.landmark[468]      # Pupil center (refined landmark)

                right_eye_inner = face_landmarks.landmark[362]  # Inner corner of right eye
                right_eye_outer = face_landmarks.landmark[263]  # Outer corner of right eye
                right_pupil = face_landmarks.landmark[473]      # Pupil center (refined landmark)

                # Upper eyelid landmarks for detecting upward movement
                left_eye_top = face_landmarks.landmark[159]   # Top eyelid of left eye
                right_eye_top = face_landmarks.landmark[386]  # Top eyelid of right eye

                # Calculate horizontal pupil position relative to the eye width
                left_eye_ratio = (left_pupil.x - left_eye_inner.x) / (left_eye_outer.x - left_eye_inner.x)
                right_eye_ratio = (right_pupil.x - right_eye_inner.x) / (right_eye_outer.x - right_eye_inner.x)

                # Calculate vertical pupil position relative to the eye height
                left_eye_vertical = (left_pupil.y - left_eye_top.y)  # Distance from upper eyelid
                right_eye_vertical = (right_pupil.y - right_eye_top.y)

                # Tuning parameters
                horizontal_threshold = 0.15  # Allow small left-right movement
                upward_threshold = -0.02     # Allow small upward movement

                looking_left = left_eye_ratio < 0.3 or right_eye_ratio < 0.4
                looking_right = left_eye_ratio > 0.7 or right_eye_ratio > 0.7
                looking_up = left_eye_vertical < upward_threshold and right_eye_vertical < upward_threshold

                # Display warning messages
                if looking_left:
                    cv2.putText(frame, "⚠ Looking Left! Possible Cheating.", (50, 80),
                                cv2.FONT_HERSHEY_SIMPLEX, 0.7, (0, 255, 255), 2)
                elif looking_right:
                    cv2.putText(frame, "⚠ Looking Right! Possible Cheating.", (50, 110),
                                cv2.FONT_HERSHEY_SIMPLEX, 0.7, (0, 255, 255), 2)
                elif looking_up:
                    cv2.putText(frame, "⚠ Looking Up! Possible Cheating.", (50, 140),
                                cv2.FONT_HERSHEY_SIMPLEX, 0.7, (0, 255, 255), 2)

                # Draw landmarks for debugging
                for idx in [133, 33, 468, 362, 263, 473, 159, 386]:  # Eyes, pupils, and eyelid tops
                    x, y = int(face_landmarks.landmark[idx].x * w), int(face_landmarks.landmark[idx].y * h)
                    cv2.circle(frame, (x, y), 3, (0, 255, 0), -1)  # Green dots for reference

    else:
        cv2.putText(frame, "⚠ No face detected! Possible cheating.", (50, 50),
                    cv2.FONT_HERSHEY_SIMPLEX, 0.7, (0, 0, 255), 2)

    # Display the output
    cv2.imshow("AI-Powered Anti-Cheat System", frame)

    # Press 'q' to exit
    if cv2.waitKey(1) & 0xFF == ord('q'):
        break

# Release resources
cap.release()
cv2.destroyAllWindows()