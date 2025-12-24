import ReactDOM from 'react-dom/client'
import App from './App'
import 'antd/dist/reset.css'; // Ant Design 5 might not need this if using ConfigProvider, but good for reset. 
// Actually AntD v5 CSS is css-in-js, but reset is still useful if available or use generic css.
// Vite template usually has index.css, we should import it or clear it.
import './index.css'

ReactDOM.createRoot(document.getElementById('root')!).render(
  <App />
)
