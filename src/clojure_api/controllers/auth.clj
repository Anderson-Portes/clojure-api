(ns clojure-api.controllers.auth
  (:require [clojure-api.models.user :as user-model]
            [clojure-api.auth :as auth]
            [buddy.hashers :as hashers]))

(defn login! [{:keys [email password]}]
  (if-not (and email password)
    {:status 400 :body {:error "Os campos 'email' e 'password' são obrigatórios"}}
    (if-let [user (user-model/find-by-email email)]
      (if (hashers/check password (:password user))
        ;; Senha válida, gerar token JWT
        (let [token (auth/create-token {:id (:id user) :role_id (:role_id user) :email email})]
          {:status 200 :body {:token token :message "Autenticação realizada com sucesso"}})
        ;; Senha inválida
        {:status 401 :body {:error "E-mail ou senha inválidos"}})
      ;; Usuário não encontrado
      {:status 401 :body {:error "E-mail ou senha inválidos"}})))
