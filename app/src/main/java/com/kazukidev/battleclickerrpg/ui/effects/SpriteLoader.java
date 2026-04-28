package com.kazukidev.battleclickerrpg.ui.effects;

import android.content.Context;
import android.graphics.drawable.Drawable;

import java.io.IOException;
import java.io.InputStream;

public class SpriteLoader {
    
    public static Drawable loadEnemySprite(Context context, String spriteName) {
        try {
            InputStream is = context.getAssets()
                    .open("sprites/enemies/" + spriteName + ".webp");
            return Drawable.createFromStream(is, null);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
