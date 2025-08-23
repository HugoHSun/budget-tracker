# React + Vite

This template provides a minimal setup to get React working in Vite with HMR and some ESLint rules.

Currently, two official plugins are available:

- [@vitejs/plugin-react](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react) uses [Babel](https://babeljs.io/) for Fast Refresh
- [@vitejs/plugin-react-swc](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react-swc) uses [SWC](https://swc.rs/) for Fast Refresh

## Expanding the ESLint configuration

If you are developing a production application, we recommend using TypeScript with type-aware lint rules enabled. Check out the [TS template](https://github.com/vitejs/vite/tree/main/packages/create-vite/template-react-ts) for information on how to integrate TypeScript and [`typescript-eslint`](https://typescript-eslint.io) in your project.

# File structure

```
/frontend
├── /src
│   ├── /api
│   ├── /assets
│   ├── /components  
│   ├── /pages
│   ├── /utils
│   ├── App.css
│   ├── App.jsx
│   └── index.css
│   ├── main.jsx
├── package.json
├── vite.config.js
└── ...
```

- api: Functions for making API calls to backend

- assets: Static files like images, fonts, and other media

- components: Reusable UI elements like buttons, cards, or forms

- pages: Top-level components that represent full pages or views in your application

- utils: Contains helper functions and utilities that don't belong in other folders.