package com.example.registersystem2.util.floatingTouch.GestureHandler;

import com.example.registersystem2.util.floatingTouch.GestureType;
import com.example.registersystem2.util.floatingTouch.HandPoints;

import java.util.ArrayList;
import java.util.List;

public class GestureEngine {
    private final List<IGestureHandler> handlers = new ArrayList<>();

    public GestureEngine() {
        handlers.add(new SlideGestureHandler());
        handlers.add(new FlipGestureHandler());
        handlers.add(new DragGestureHandler());
        handlers.add(new ClickGestureHandler());
    }

    public GestureType classify(ArrayList<HandPoints> buffer) {
        for (IGestureHandler handler : handlers) {
            GestureType type = handler.detect(buffer);
            if (type != GestureType.NONE) {
                return type;
            }
        }
        return GestureType.NONE;
    }
}
