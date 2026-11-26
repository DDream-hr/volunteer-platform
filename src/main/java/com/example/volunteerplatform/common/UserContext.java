package com.example.volunteerplatform.common;

public class UserContext {
    private static final ThreadLocal<Long> CURRENT = new ThreadLocal<>();

    public static void set(Long volunteerId) {CURRENT.set(volunteerId);}
    public static Long get(){return CURRENT.get();}
    public static void clear(){CURRENT.remove();}
}
