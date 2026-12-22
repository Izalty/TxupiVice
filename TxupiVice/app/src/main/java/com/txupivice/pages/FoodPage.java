package com.txupivice.pages;

import com.txupivice.MainActivity;
import com.txupivice.R;
import com.txupivice.game.Food;
import com.txupivice.ui.TxupiView;

public class FoodPage extends LcdPage {
    private final TxupiView sprite;

    public FoodPage(MainActivity act) {
        super(act, R.layout.page_food);
        sprite = find(R.id.sprite);
        find(R.id.btnFood).setOnClickListener(v -> eat(Food.COMIDA));
        find(R.id.btnSnack).setOnClickListener(v -> eat(Food.GOLOSINA));
    }

    private void eat(Food f) {
        game.feed(f);
        act.goHome();
    }

    @Override
    public void refresh() {
        sprite.setForm(game.form());
    }
}
