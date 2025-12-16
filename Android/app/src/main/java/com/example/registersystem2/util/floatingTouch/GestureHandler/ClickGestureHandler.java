package com.example.registersystem2.util.floatingTouch.GestureHandler;


import com.example.registersystem2.util.floatingTouch.GestureType;
import com.example.registersystem2.util.floatingTouch.HandPoints;

import java.util.ArrayList;

public class ClickGestureHandler implements IGestureHandler {

    @Override
    public GestureType detect(ArrayList<HandPoints> buffer) {

        HandPoints firstClose = GestureUtils.getFirstFingerClose(buffer);
        if (firstClose == null) return GestureType.NONE;

        HandPoints latest = buffer.get(buffer.size() - 1);

        boolean latestClosed = GestureUtils.isFingerClosed(
                latest.getPoint(HandPoints.HandLandmark.INDEX_FINGER_TIP),
                latest.getPoint(HandPoints.HandLandmark.THUMB_TIP)
        );

        long dt = latest.getTimestamp() - firstClose.getTimestamp();

        if (!latestClosed && dt <= 500) {
            return GestureType.CLICK;
        }

        return GestureType.NONE;
    }
}
