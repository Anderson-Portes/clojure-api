(ns clojure-api.controllers.user
  (:require [clojure-api.models.user :as user-model]
            [buddy.hashers :as hashers]))

(defn get-all-users []
  {:status 200
   :body {:users (user-model/find-all)}})

(defn get-user-by-id [id]
  (if-let [user (user-model/find-by-id (Integer/parseInt id))]
    {:status 200 :body user}
    {:status 404 :body {:error "Usuário não encontrado"}}))

(defn create-user! [body]
  (let [{:keys [name email password role_id]} body]
    (cond
      (not name)     {:status 400 :body {:error "Campo 'name' é obrigatório"}}
      (not email)    {:status 400 :body {:error "Campo 'email' é obrigatório"}}
      (not password) {:status 400 :body {:error "Campo 'password' é obrigatório"}}
      (user-model/find-by-email email)
                     {:status 409 :body {:error "E-mail já cadastrado"}}
      :else
      (let [hashed-pw (hashers/derive password)
            result    (user-model/create! {:name name :email email :password hashed-pw :role_id role_id})
            new-id    (get result (keyword "last_insert_rowid()"))]
        {:status 201
         :body {:id new-id :name name :email email :role_id role_id}}))))

(defn update-user! [id body]
  (let [parsed-id (Integer/parseInt id)]
    (if-not (user-model/find-by-id parsed-id)
      {:status 404 :body {:error "Usuário não encontrado"}}
      (let [hashed-pw (when-let [pw (:password body)] (hashers/derive pw))
            data      (cond-> (select-keys body [:name :email :role_id])
                        hashed-pw (assoc :password hashed-pw))]
        (user-model/update! parsed-id data)
        {:status 200 :body {:message "Usuário atualizado com sucesso"}}))))

(defn delete-user! [id]
  (let [parsed-id (Integer/parseInt id)]
    (if-not (user-model/find-by-id parsed-id)
      {:status 404 :body {:error "Usuário não encontrado"}}
      (do
        (user-model/delete! parsed-id)
        {:status 200 :body {:message "Usuário deletado com sucesso"}}))))
