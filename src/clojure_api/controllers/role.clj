(ns clojure-api.controllers.role
  (:require [clojure-api.models.role :as role-model]))

(defn get-all-roles []
  {:status 200
   :body {:roles (role-model/find-all)}})

(defn get-role-by-id [id]
  (if-let [role (role-model/find-by-id (Integer/parseInt id))]
    {:status 200 :body role}
    {:status 404 :body {:error "Papel não encontrado"}}))

(defn create-role! [body]
  (let [{:keys [name description permission_ids]} body]
    (cond
      (not name) {:status 400 :body {:error "Campo 'name' é obrigatório"}}
      (role-model/find-by-name name)
                 {:status 409 :body {:error "Papel já existente com esse nome"}}
      :else
      (let [result (role-model/create! {:name name :description description})
            new-id (get result (keyword "last_insert_rowid()"))]
        (when (seq permission_ids)
          (role-model/set-permissions! new-id permission_ids))
        {:status 201
         :body {:id new-id :name name :description description :permission_ids permission_ids}}))))

(defn update-role! [id body]
  (let [parsed-id (Integer/parseInt id)]
    (if-not (role-model/find-by-id parsed-id)
      {:status 404 :body {:error "Papel não encontrado"}}
      (do
        (role-model/update! parsed-id (select-keys body [:name :description]))
        (when (contains? body :permission_ids)
          (role-model/set-permissions! parsed-id (:permission_ids body)))
        {:status 200 :body {:message "Papel atualizado com sucesso"}}))))

(defn delete-role! [id]
  (let [parsed-id (Integer/parseInt id)]
    (if-not (role-model/find-by-id parsed-id)
      {:status 404 :body {:error "Papel não encontrado"}}
      (do
        ;; Em um cenário mais robusto, aqui checaríamos se há usuários atrelados
        (role-model/delete! parsed-id)
        {:status 200 :body {:message "Papel deletado com sucesso"}}))))
