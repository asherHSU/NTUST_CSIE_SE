package com.example.registersystem2.util.floatingTouch.GestureHandler;

import com.example.registersystem2.util.floatingTouch.GestureType;
import com.example.registersystem2.util.floatingTouch.HandPoints;

import java.util.ArrayList;

public interface IGestureHandler {
    GestureType detect(ArrayList<HandPoints> buffer);
}
