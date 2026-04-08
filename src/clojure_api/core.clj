(ns clojure-api.core
  (:require [compojure.core :refer [defroutes GET]]
            [compojure.route :as route]
            [ring.adapter.jetty :as jetty]
            [ring.middleware.json :refer [wrap-json-body wrap-json-response]]
            [ring.middleware.params :refer [wrap-params]]
            [clojure-api.db :as db]
            [clojure-api.routes.user :refer [user-routes]]
            [clojure-api.routes.role :refer [role-routes]]
            [clojure-api.routes.permission :refer [permission-routes]]
            [clojure-api.routes.auth :refer [auth-routes]]
            [buddy.auth.middleware :refer [wrap-authentication wrap-authorization]]
            [clojure-api.auth :as auth])
  (:gen-class))

;; --- Rotas globais ---
(defroutes app-routes
  (GET "/health" []
    {:status 200 :body {:status "ok"}})

  user-routes
  role-routes
  permission-routes
  auth-routes

  (route/not-found {:status 404 :body {:error "Rota não encontrada"}}))

;; --- Middleware ---
(def app
  (-> app-routes
      wrap-json-response
      (wrap-json-body {:keywords? true})
      wrap-params
      (wrap-authentication auth/auth-backend)))

;; --- Entry point ---
(defn -main [& args]
  (println "📦 Executando migrations...")
  (db/migrate!)
  (println "✅ Banco de dados pronto.")
  (println "🚀 Servidor iniciando na porta 3100...")
  (jetty/run-jetty app {:port 3100 :join? true}))

