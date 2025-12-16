package com.example.registersystem2.util.floatingTouch.GestureHandler;

import com.example.registersystem2.util.floatingTouch.GestureType;
import com.example.registersystem2.util.floatingTouch.HandPoints;

import java.util.ArrayList;

public class FlipGestureHandler implements IGestureHandler {
    private static final long FLIP_MIN_DURATION = 200; // ms
    private static final long FLIP_MAX_DURATION = 500; // ms

    @Override
    public GestureType detect(ArrayList<HandPoints> buffer) {
        if (buffer == null || buffer.size() < 2) return GestureType.NONE;

        ArrayList<DynamicGestureInfo> frames = buildFrames(buffer);
        DynamicGestureInfo last = frames.get(frames.size() - 1);

        for (int i = frames.size() - 1; i >= 0; i--) {
            DynamicGestureInfo frame = frames.get(i);
            if (!frame.isValid() || !last.isValid()) break;

            if (frame.isSideSwappedComparedTo(last)) {
                long timeDiff = buffer.get(buffer.size() - 1).getTimestamp()
                        - buffer.get(i).getTimestamp();

                if (isFlipTimeWindow(timeDiff)) {
                    return GestureType.FLIP;
                } else {
                    break;
                }
            }
        }
        return GestureType.NONE;
    }

    private boolean isFlipTimeWindow(long diff) {
        return diff >= FLIP_MIN_DURATION && diff <= FLIP_MAX_DURATION;
    }

    private ArrayList<DynamicGestureInfo> buildFrames(ArrayList<HandPoints> list) {
        ArrayList<DynamicGestureInfo> frames = new ArrayList<>();
        for (int i = 1; i < list.size(); i++) {
            frames.add(new DynamicGestureInfo(list.get(i - 1), list.get(i)));
        }
        return frames;
    }
}
