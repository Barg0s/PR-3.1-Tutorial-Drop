package com.davidbargados.items;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Rectangle;

public class Bucket {

    public Sprite sprite;
    public Rectangle bounds;

    public Bucket(Texture texture) {
        sprite = new Sprite(texture);

        sprite.setSize(100, 100);
        sprite.setPosition(400 - 50, 50);

        bounds = new Rectangle();
    }

    public void update() {
        bounds.set(
            sprite.getX(),
            sprite.getY(),
            sprite.getWidth(),
            sprite.getHeight()
        );
    }

    public void moveX(float amount) {
        sprite.translateX(amount);
    }

    public void setCenterX(float x) {
        sprite.setCenterX(x);
    }

    public void clamp(float worldWidth) {
        sprite.setX(Math.max(0, Math.min(sprite.getX(), worldWidth - sprite.getWidth())));
    }

    public boolean overlaps(Rectangle other) {
        return bounds.overlaps(other);
    }
}
