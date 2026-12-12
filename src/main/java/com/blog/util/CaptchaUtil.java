package com.blog.util;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.SecureRandom;
import javax.imageio.ImageIO;

public final class CaptchaUtil {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String ALPHABET = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    public static final long TTL_MILLIS = 120_000L;
    public static final String SESSION_KEY = "loginCaptcha";
    private CaptchaUtil() {}

    public record Challenge(String answer, long expiresAt) {
        public boolean matches(String input, long now) {
            return now < expiresAt && input != null && answer.equalsIgnoreCase(input.strip());
        }
    }
    public record Generated(Challenge challenge, byte[] png) {}

    public static Generated generate(long now) throws IOException {
        StringBuilder answer = new StringBuilder(4);
        for (int i = 0; i < 4; i++) answer.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        int width = 152, height = 48;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(237, 243, 251)); g.fillRect(0, 0, width, height);
            for (int i = 0; i < 12; i++) {
                g.setColor(new Color(130 + RANDOM.nextInt(80), 140 + RANDOM.nextInt(70), 150 + RANDOM.nextInt(60)));
                g.drawLine(RANDOM.nextInt(width), RANDOM.nextInt(height), RANDOM.nextInt(width), RANDOM.nextInt(height));
            }
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 30));
            for (int i = 0; i < 4; i++) {
                g.setColor(new Color(RANDOM.nextInt(75), 35 + RANDOM.nextInt(65), 65 + RANDOM.nextInt(85)));
                g.drawString(answer.substring(i, i + 1), 12 + i * 33, 33 + RANDOM.nextInt(7) - 3);
            }
            for (int i = 0; i < 65; i++) {
                g.setColor(new Color(120, 145, 180, 130));
                g.fillOval(RANDOM.nextInt(width), RANDOM.nextInt(height), 2, 2);
            }
        } finally { g.dispose(); }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        if (!ImageIO.write(image, "png", out)) throw new IOException("PNG encoder unavailable");
        return new Generated(new Challenge(answer.toString(), now + TTL_MILLIS), out.toByteArray());
    }
}
