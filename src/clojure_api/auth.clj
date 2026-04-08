(ns clojure-api.auth
  (:require [buddy.sign.jwt :as jwt]
            [buddy.auth.backends.token :refer [jws-backend]]
            [clojure-api.models.permission :as permission])
  (:import (java.util Date)))

;; Chave secreta. Num ambiente de produção, não guarde a chave no código.
;; Utilize variáveis de ambiente (e.g. System/getenv)
(def secret "super-secret-key-change-me")

;; Configuração do backend para o Token JWT
(def auth-backend (jws-backend {:secret secret :options {:alg :hs256}}))

(defn create-token
  "Gera um JSON Web Token para uma dada identidade de usuário (ex: {:id 1 :role_id 2})"
  [user-info]
  (let [;; expira em 24 horas (24 * 60 * 60 = 86400 segundos)
        exp-time (+ (quot (System/currentTimeMillis) 1000) 86400)
        claims   (merge user-info {:exp exp-time})]
    (jwt/sign claims secret {:alg :hs256})))

(defn wrap-rbac
  "Middleware que verifica se a Role fornecida pelo token contem autorização
  para a ação e o modelo informados."
  [handler action model]
  (fn [req]
    (let [identity (:identity req)
          role-id (:role_id identity)]
      (cond
        (nil? identity)
        {:status 401 :body {:error "Não autenticado"}}

        (nil? role-id)
        {:status 403 :body {:error "Sem permissões de acesso (role_id vazia)"}}

        (permission/has-permission? role-id action model)
        (handler req)

        :else
        {:status 403 :body {:error (str "Acesso negado para a ação '" action "' no modelo '" model "'")}}))))
