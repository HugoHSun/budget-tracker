import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter as Router } from 'react-router-dom'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { ReactQueryDevtools } from '@tanstack/react-query-devtools'

import './index.css'
import App from './App.jsx'
import {seedBudgets} from "@/utils/seedBudgets.js";
import { AuthProvider } from "@/auth/AuthProvider.js";

seedBudgets()

// Central cache/policy for the whole app
const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      // Keep successful data fresh for 5 minutes (tweak per resource later)
      staleTime: 5 * 60 * 1000,
      // Avoid noisy refetches when tab regains focus while you’re developing
      refetchOnWindowFocus: false,
      // Reasonable retry while debugging APIs
      retry: 1,
      // Surface errors to components (you can add a global error boundary later)
      throwOnError: false,
    },
    mutations: {
      retry: 0,
    },
  },
})

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <Router>
      <QueryClientProvider client={queryClient}>
        <AuthProvider>
          <App />
        </AuthProvider>
        <ReactQueryDevtools initialIsOpen={false} />
      </QueryClientProvider>
    </Router>
  </StrictMode>,
)
