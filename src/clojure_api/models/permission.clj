(ns clojure-api.models.permission
  (:require [next.jdbc :as jdbc]
            [next.jdbc.result-set :as rs]
            [clojure-api.db :refer [datasource]]))

(def ^:private opts {:builder-fn rs/as-unqualified-lower-maps})

(defn find-all []
  (jdbc/execute! datasource ["SELECT id, action, model FROM permissions"] opts))

(defn has-permission? [role-id action model]
  (let [query ["SELECT 1 FROM role_permissions rp
                JOIN permissions p ON p.id = rp.permission_id
                WHERE rp.role_id = ? AND p.action = ? AND p.model = ?"
               role-id action model]
        result (jdbc/execute! datasource query opts)]
    (boolean (seq result))))
