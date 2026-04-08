(ns clojure-api.models.role
  (:require [next.jdbc :as jdbc]
            [next.jdbc.result-set :as rs]
            [clojure-api.db :refer [datasource]]))

(def ^:private opts {:builder-fn rs/as-unqualified-lower-maps})

(defn get-permissions [role-id]
  (map :permission_id
       (jdbc/execute! datasource
         ["SELECT permission_id FROM role_permissions WHERE role_id = ?" role-id]
         opts)))

(defn set-permissions! [role-id permission-ids]
  (jdbc/with-transaction [tx datasource]
    (jdbc/execute! tx ["DELETE FROM role_permissions WHERE role_id = ?" role-id])
    (doseq [pid permission-ids]
      (jdbc/execute! tx ["INSERT INTO role_permissions (role_id, permission_id) VALUES (?, ?)" role-id pid]))))

(defn- attach-permissions [role]
  (if role
    (assoc role :permission_ids (get-permissions (:id role)))
    role))

(defn find-all []
  (map attach-permissions
       (jdbc/execute! datasource ["SELECT id, name, description FROM roles"] opts)))

(defn find-by-id [id]
  (attach-permissions
    (jdbc/execute-one! datasource ["SELECT id, name, description FROM roles WHERE id = ?" id] opts)))

(defn find-by-name [name]
  (jdbc/execute-one! datasource ["SELECT id, name, description FROM roles WHERE name = ?" name] opts))

(defn create! [{:keys [name description]}]
  (jdbc/execute-one! datasource
    ["INSERT INTO roles (name, description) VALUES (?, ?)" name description]
    (assoc opts :return-keys true)))

(defn update! [id {:keys [name description]}]
  (jdbc/execute-one! datasource
    ["UPDATE roles SET name = COALESCE(?, name),
                       description = COALESCE(?, description)
      WHERE id = ?" name description id]
    opts))

(defn delete! [id]
  (jdbc/execute-one! datasource ["DELETE FROM roles WHERE id = ?" id] opts))
