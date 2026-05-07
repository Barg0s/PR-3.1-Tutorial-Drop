package com.davidbargados.items;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Rectangle;

public class Drop {

    public Sprite sprite;
    public Rectangle bounds;

    public float speed;

    public Drop(Texture texture, float x, float y, float speed) {

        this.speed = speed;

        sprite = new Sprite(texture);

        sprite.setSize(100, 100);
        sprite.setPosition(x, y);

        bounds = new Rectangle();
    }

    public void update(float delta) {
        sprite.translateY(-speed * delta);

        bounds.set(
            sprite.getX(),
            sprite.getY(),
            sprite.getWidth(),
            sprite.getHeight()
        );
    }

    public boolean isOutOfScreen() {
        return sprite.getY() < -sprite.getHeight();
    }

    public boolean hitsBucket(Bucket bucket) {

        float dx = sprite.getX();
        float dy = sprite.getY();

        float bx = bucket.sprite.getX();
        float by = bucket.sprite.getY();
        float bw = bucket.sprite.getWidth();
        float bh = bucket.sprite.getHeight();

        boolean insideX = dx + sprite.getWidth() > bx && dx < bx + bw;

        boolean fromTop = dy <= by + bh && dy >= by + bh - 20;

        return insideX && fromTop;
    }
}
