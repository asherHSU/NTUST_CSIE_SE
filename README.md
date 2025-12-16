# RegisterSystem2

## Docker 指令
- docker build -t <伺服器取名> .
- docker run -d -p 5000:5000 --name <顯示在docker的名字> <伺服器取名>

## Postman Call API
- 把postman_collection.json丟進去postman給他run一遍

## 專案結構
```
repo/
├─ Android/ # android 端程式
│ ├─ app/java
│ │ └─ MainActivity.java # 程式進入點
│ └── res/ # App資源
│   ├── drawable/ #存放icon, 圖片
│   ├── layout/ #UI版面
│   │   └── activity_main.xml
│   └── values/ #各ui屬性資源
│       ├── colors.xml
│       ├── dimens.xml
│       ├── strings.xml
│       └── themes.xml
└─ Server/ # 後端DataBase
```

## Android 版本設定

- **compileSdk** 34
- **targetSdk** 34
- **minSdk** 29
- **gradle** 8.13.0

## conda 環境
```bash
conda create -n ntust_SE python=3.12 -y
conda activate ntust_SE
```

## 安裝 python 依賴
```bash
cd Server
pip install -e .
```


## 安裝 vue.js 環境
安裝node.js (選msi安裝檔): https://nodejs.org/zh-tw/download
安裝完成後重新啟動vscode
```bash
cd Client/vue_admin
npm install --global @vue/cli
npm install @vue/cli-service --save-dev
npm install
npm install vue-router
npm install -D tailwindcss@3 postcss autoprefixer
npm install axios
npx tailwindcss init
```

### 確認安裝成功
```bash
vue -V
```
應顯示
```bash
@vue/cli 5.0.9
```

### 啟動環境
```bash
cd Client/vue_admin
npm run serve
```

在chrome瀏覽器輸入終端機顯示的對應ip (local: 本機, network: 同網域裝置) :  
```bash
 App running at:  
  -Local:   http://localhost:8080/  
  -Network: http://10.243.43.42:8080/
```
note: 10.243.43.42 改成終端機的ip
