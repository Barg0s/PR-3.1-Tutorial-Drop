package com.davidbargados;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.davidbargados.items.Drop;
import com.davidbargados.items.Bucket;

public class GameScreen implements Screen {
    final Main game;
    Texture backgroundTexture;
    Texture gameOverTexture;
    Texture bucketTexture;
    Texture dropTexture;
    Texture bg;
    Sound dropSound;
    Sound gameOverSound;
    Music music;
    Bucket bucket;
    Array<Drop> drops;
    Vector2 touchPos;
    float dropTimer;
    int dropsCount;
    float speed = 200f;
    boolean gameOver = false;

    public GameScreen(final Main game) {
        this.game = game;
        backgroundTexture = new Texture("bgg.png");
        gameOverTexture = new Texture("GameOver.jpg");
        bucketTexture = new Texture("bucket.png");
        dropTexture = new Texture("drop.png");
        dropSound = Gdx.audio.newSound(Gdx.files.internal("drop.mp3"));
        gameOverSound = Gdx.audio.newSound(Gdx.files.internal("wahwahwah.mp3"));
        music = Gdx.audio.newMusic(Gdx.files.internal("music.mp3"));
        music.setLooping(true);
        music.setVolume(0.5f);
        bucket = new Bucket(bucketTexture);
        drops = new Array<>();
        touchPos = new Vector2();
    }

    @Override
    public void show() {
        music.play();
    }

    @Override
    public void render(float delta) {

        input();

        if (!gameOver) {
            logic();
        }

        draw();
    }

    private void input() {
        if (gameOver) {
            if (Gdx.input.isTouched()) {
                restart();
            }
            return;
        }

        float speed = 400f;

        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            bucket.moveX(speed * Gdx.graphics.getDeltaTime());
        }

        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            bucket.moveX(-speed * Gdx.graphics.getDeltaTime());
        }

        if (Gdx.input.isTouched()) {
            touchPos.set(Gdx.input.getX(), Gdx.input.getY());
            game.viewport.unproject(touchPos);
            bucket.setCenterX(touchPos.x);
        }
    }

    private void logic() {

        float worldWidth = game.viewport.getWorldWidth();
        bucket.clamp(worldWidth);
        bucket.update();

        for (int i = drops.size - 1; i >= 0; i--) {
            Drop drop = drops.get(i);
            drop.update(Gdx.graphics.getDeltaTime());
            if (drop.sprite.getY() < 0) {
                gameOver = true;
                music.stop();
                gameOverSound.play();
                return;
            }
            if (drop.hitsBucket(bucket)) {
                dropsCount++;
                if (dropsCount % 10 == 0) {
                    speed += 50f;
                }
                drops.removeIndex(i);
                dropSound.play();
            }

            if (drop.isOutOfScreen()) {
                drops.removeIndex(i);
            }
        }

        dropTimer += Gdx.graphics.getDeltaTime();

        if (dropTimer > 1f) {
            dropTimer = 0;
            crearDrop();
        }
    }

    private void crearDrop() {
        float worldWidth = game.viewport.getWorldWidth();
        float worldHeight = game.viewport.getWorldHeight();
        float x = MathUtils.random(0f, worldWidth - 100);
        float y = worldHeight;
        drops.add(new Drop(dropTexture, x, y, speed));
    }

    private void draw() {
        ScreenUtils.clear(Color.BLACK);
        game.viewport.apply();
        game.batch.setProjectionMatrix(game.viewport.getCamera().combined);
        game.batch.begin();
        float worldWidth = game.viewport.getWorldWidth();
        float worldHeight = game.viewport.getWorldHeight();
        if (gameOver) {
            bg = gameOverTexture;
        } else {
            bg = backgroundTexture;
        }
        game.batch.draw(bg, 0, 0, worldWidth, worldHeight);

        if (!gameOver) {
            bucket.sprite.draw(game.batch);
        }

        for (Drop drop : drops) {
            drop.sprite.draw(game.batch);
        }

        game.font.draw(game.batch,"Puntuació: " + dropsCount,20,worldHeight - 20);
        game.font.draw(game.batch,"FPS: " + Gdx.graphics.getFramesPerSecond(),20,worldHeight - 50);

        if (gameOver) {
            drops.clear();
            game.font.draw(game.batch,"Puntuació final: " + dropsCount,worldWidth / 2 - 80,worldHeight / 2 - 40);
            game.font.draw(game.batch,"Toca per reiniciar ",worldWidth / 2 - 70,worldHeight / 2 - 80);
        }
        game.batch.end();
    }

    private void restart() {
        gameOver = false;
        dropsCount = 0;
        dropTimer = 0;
        drops.clear();
        bucket = new Bucket(bucketTexture);
        music.play();
    }

    @Override public void resize(int width, int height) {
        game.viewport.update(width, height, true);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {

        backgroundTexture.dispose();
        gameOverTexture.dispose();

        bucketTexture.dispose();
        dropTexture.dispose();

        dropSound.dispose();
        gameOverSound.dispose();
        music.dispose();
    }
}
