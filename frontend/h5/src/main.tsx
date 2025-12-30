// React 19 兼容性补丁 - 必须在 ReactDOM 之前导入！
import '@ant-design/v5-patch-for-react-19'

import ReactDOM from 'react-dom/client'
import App from './App'
import './index.css'
import 'antd-mobile/es/global'
import ErrorBoundary from './components/ErrorBoundary'

ReactDOM.createRoot(document.getElementById('root')!).render(
  <ErrorBoundary>
    <App />
  </ErrorBoundary>,
)


