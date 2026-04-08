(ns clojure-api.models.user
  (:require [next.jdbc :as jdbc]
            [next.jdbc.result-set :as rs]
            [clojure-api.db :refer [datasource]]))

(def ^:private opts {:builder-fn rs/as-unqualified-lower-maps})

(defn find-all []
  (jdbc/execute! datasource ["
    SELECT u.id, u.name, u.email, u.created_at, u.role_id, r.name as role_name
    FROM users u
    LEFT JOIN roles r ON u.role_id = r.id"] opts))

(defn find-by-id [id]
  (jdbc/execute-one! datasource ["
    SELECT u.id, u.name, u.email, u.created_at, u.role_id, r.name as role_name
    FROM users u
    LEFT JOIN roles r ON u.role_id = r.id
    WHERE u.id = ?" id] opts))

(defn find-by-email [email]
  (jdbc/execute-one! datasource ["SELECT * FROM users WHERE email = ?" email] opts))

(defn create! [{:keys [name email password role_id]}]
  (jdbc/execute-one! datasource
    ["INSERT INTO users (name, email, password, role_id) VALUES (?, ?, ?, ?)" name email password role_id]
    (assoc opts :return-keys true)))

(defn update! [id {:keys [name email password role_id]}]
  (jdbc/execute-one! datasource
    ["UPDATE users SET name = COALESCE(?, name),
                       email = COALESCE(?, email),
                       password = COALESCE(?, password),
                       role_id = COALESCE(?, role_id)
      WHERE id = ?" name email password role_id id]
    opts))

(defn delete! [id]
  (jdbc/execute-one! datasource ["DELETE FROM users WHERE id = ?" id] opts))
