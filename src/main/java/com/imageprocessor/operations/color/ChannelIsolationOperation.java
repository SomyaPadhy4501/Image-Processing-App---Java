package com.imageprocessor.operations.color;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.operations.ImageOperation;

/**
 * Isolates a single color channel (R, G, or B), zeroing out the other two.
 */
public class ChannelIsolationOperation implements ImageOperation {

    /**
     * Specifies which channel to isolate.
     */
    public enum Channel {
        RED, GREEN, BLUE
    }

    private final Channel channel;

    public ChannelIsolationOperation(Channel channel) {
        if (channel == null) {
            throw new IllegalArgumentException("Channel cannot be null");
        }
        this.channel = channel;
    }

    public Channel getChannel() {
        return channel;
    }

    @Override
    public ImageModel apply(ImageModel source) {
        int width = source.getWidth();
        int height = source.getHeight();
        ImageModel result = new ImageModel(width, height);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Pixel p = source.getPixel(x, y);
                int r = channel == Channel.RED ? p.getR() : 0;
                int g = channel == Channel.GREEN ? p.getG() : 0;
                int b = channel == Channel.BLUE ? p.getB() : 0;

                result.setPixel(x, y, new Pixel(r, g, b, p.getA()));
            }
        }

        return result;
    }

    @Override
    public String getName() {
        return "Channel Isolation (" + channel.name() + ")";
    }
}
