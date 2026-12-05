# NoteGlow Tuner (Fabric 26.1 / クライアント専用)

## 機能
- **発光演出**: 音ブロックが鳴った瞬間、6面が白っぽく約5tick光る（音階に関係なく単色）。色は変更可。サーバーMOD不要。
- **チューニングGUI**: `Ctrl + 右クリック` で音ブロックにピアノ鍵盤GUIを表示（F#3〜F#5）。鍵盤をクリックすると目標の音まで自動で右クリックを送る（サーバーの反応を待つのでマルチでもズレにくい）。
- **音名表示**: `Ctrl` を押しながら音ブロックを見ると、アクションバーに音名・値・楽器を表示。
- **MIDIキーボード入力**: 見ている音ブロックをMIDI鍵盤で調律。

## コマンド
- `/noteglow` … 発光のON/OFF切替（`on` / `off` も可）
- `/noteglow color <white|yellow|orange|red|pink|purple|blue|aqua|green|#RRGGBB>` … 光る色
- `/noteglow ticks <1-100>` … 光る長さ（tick単位、1tick=50ms。デフォルト5）
- `/noteglow density <1-30>` … 光の粒の量
- `/notemidi list` / `/notemidi use <番号>` / `/notemidi off`

設定は `config/noteglowtuner.properties` に保存されます。

## ビルド
Java 25 / Gradle 9.4 以上が必要です（26.1は難読化なし・Mojang名・Loom 1.15）。
```
gradle wrapper --gradle-version 9.4.0   # 初回のみ（またはFabricテンプレートのwrapperをコピー）
./gradlew build
```
`build/libs/noteglow-tuner-1.0.0.jar` を `mods` フォルダへ（Fabric API も必要）。

`gradle.properties` のバージョン（Loader / Fabric API / Loom）が合わない場合は、
https://fabricmc.net/develop/ の 26.1 の値に更新してください。
