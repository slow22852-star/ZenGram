package org.telegram.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessagesController;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;

/**
 * ZenGram's two-section settings page.
 * Preferences are local to this installation; server-side Telegram capabilities
 * are not bypassed by these switches.
 */
public class ZenGramSettingsActivity extends BaseFragment {

    private SharedPreferences preferences;

    public ZenGramSettingsActivity() {
        super();
    }

    @Override
    public View createView(Context context) {
        preferences = context.getSharedPreferences("zengram_settings", Context.MODE_PRIVATE);
        actionBar.setBackButtonImage(org.telegram.messenger.R.drawable.ic_ab_back);
        actionBar.setTitle("ZenGram");
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(18), AndroidUtilities.dp(16), AndroidUtilities.dp(28));
        scroll.addView(root, new ScrollView.LayoutParams(-1, -2));

        addHeader(context, root, "БЕЗОПАСНОСТЬ");
        addSwitch(context, root, "Режим безопасности", "Включает доступные проверки файлов в ZenGram.", "security_enabled", true);
        addSwitch(context, root, "Предупреждать о файлах", "Показывать предупреждение перед открытием вложений.", "warn_files", true);
        addInfo(context, root, "Сканирование файлов появится в меню сообщения после подключения полноценного антивирусного движка. Сейчас клиент не заявляет, что файл проверен или безопасен.");

        addHeader(context, root, "РЕЖИМ ПРИЗРАКА");
        addSwitch(context, root, "Режим призрака", "Общий переключатель дополнительных настроек приватности.", "ghost_enabled", false);
        addSwitch(context, root, "Не отправлять отметку о прочтении", "Работает только там, где это допускает протокол Telegram.", "ghost_read", false);
        addSwitch(context, root, "Скрывать статус «в сети»", "Не отменяет серверные ограничения Telegram.", "ghost_online", false);
        addSwitch(context, root, "Скрывать статус набора текста", "Возможность зависит от типа чата и сервера.", "ghost_typing", false);
        addSwitch(context, root, "Визуальные функции Premium", "Локальное оформление интерфейса; не выдаёт серверный Premium.", "premium_visual", true);

        addHeader(context, root, "СТИЛЬ ОБЩЕНИЯ");
        addChoice(context, root, "Деловой", "Использовать корректную и формальную манеру общения.", "business");
        addChoice(context, root, "Обычный", "Стандартный стиль. Используется по умолчанию.", "normal");
        addChoice(context, root, "Фембой", "Лёгкая игривая манера общения.", "femboy");

        addHeader(context, root, "ПРОКСИ");
        addInfo(context, root, "Настройка прокси находится в стандартном разделе Telegram: Настройки → Данные и память → Настройки прокси. Прокси меняет сетевой маршрут, но не гарантирует сокрытие всех данных о местоположении.");

        fragmentView = scroll;
        return fragmentView;
    }

    private void addHeader(Context context, LinearLayout root, String title) {
        TextView view = new TextView(context);
        view.setText(title);
        view.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueHeader));
        view.setTextSize(13);
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setPadding(AndroidUtilities.dp(4), AndroidUtilities.dp(22), AndroidUtilities.dp(4), AndroidUtilities.dp(8));
        root.addView(view, LayoutHelper.createLinear(-1, 38));
    }

    private void addInfo(Context context, LinearLayout root, String text) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
        view.setTextSize(13);
        view.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(10), AndroidUtilities.dp(12), AndroidUtilities.dp(12));
        view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        root.addView(view, LayoutHelper.createLinear(-1, -2, 0, 0, 0, 8));
    }

    private void addSwitch(Context context, LinearLayout root, String title, String subtitle, String key, boolean defaultValue) {
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(9), AndroidUtilities.dp(12), AndroidUtilities.dp(9));
        row.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));

        LinearLayout labels = new LinearLayout(context);
        labels.setOrientation(LinearLayout.VERTICAL);
        TextView name = new TextView(context);
        name.setText(title);
        name.setTextSize(16);
        name.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        TextView description = new TextView(context);
        description.setText(subtitle);
        description.setTextSize(12);
        description.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
        labels.addView(name);
        labels.addView(description);
        row.addView(labels, new LinearLayout.LayoutParams(0, -2, 1));

        Switch toggle = new Switch(context);
        toggle.setChecked(preferences.getBoolean(key, defaultValue));
        toggle.setOnCheckedChangeListener((button, checked) -> preferences.edit().putBoolean(key, checked).apply());
        row.addView(toggle, LayoutHelper.createLinear(-2, -2, Gravity.CENTER_VERTICAL, 8, 0, 0, 0));
        row.setOnClickListener(v -> toggle.setChecked(!toggle.isChecked()));
        root.addView(row, LayoutHelper.createLinear(-1, -2));
        addDivider(context, root);
    }

    private void addChoice(Context context, LinearLayout root, String title, String subtitle, String value) {
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(10), AndroidUtilities.dp(12), AndroidUtilities.dp(10));
        row.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        LinearLayout labels = new LinearLayout(context);
        labels.setOrientation(LinearLayout.VERTICAL);
        TextView name = new TextView(context);
        name.setText(title);
        name.setTextSize(16);
        name.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        TextView desc = new TextView(context);
        desc.setText(subtitle);
        desc.setTextSize(12);
        desc.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
        labels.addView(name);
        labels.addView(desc);
        row.addView(labels, new LinearLayout.LayoutParams(0, -2, 1));
        TextView selected = new TextView(context);
        selected.setText(preferences.getString("chat_style", "normal").equals(value) ? "✓" : "");
        selected.setTextSize(20);
        selected.setTextColor(Theme.getColor(Theme.key_featuredStickers_addButton));
        row.addView(selected);
        row.setOnClickListener(v -> {
            preferences.edit().putString("chat_style", value).apply();
            if (fragmentView != null) {
                View view = createView(context);
                if (view != null) {
                    fragmentView = view;
                }
            }
        });
        root.addView(row, LayoutHelper.createLinear(-1, -2));
        addDivider(context, root);
    }

    private void addDivider(Context context, LinearLayout root) {
        View divider = new View(context);
        divider.setBackgroundColor(Theme.getColor(Theme.key_divider));
        root.addView(divider, LayoutHelper.createLinear(-1, 1));
    }
}
