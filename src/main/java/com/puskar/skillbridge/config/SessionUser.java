package com.puskar.skillbridge.config;

import com.puskar.skillbridge.model.Organizer;
import com.puskar.skillbridge.model.Student;
import com.puskar.skillbridge.model.User;
import jakarta.servlet.http.HttpSession;

/** Keeps the signed-in user available to JSPs via ${currentUser}, ${student} and ${organizer}. */
public final class SessionUser {

    private SessionUser() {
    }

    public static void set(HttpSession session, User user) {
        session.setAttribute("currentUser", user);
        session.removeAttribute("student");
        session.removeAttribute("organizer");
        if (user instanceof Student student) {
            session.setAttribute("student", student);
        } else if (user instanceof Organizer organizer) {
            session.setAttribute("organizer", organizer);
        }
    }
}
