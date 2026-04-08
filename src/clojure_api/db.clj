(ns clojure-api.db
  (:require [next.jdbc :as jdbc]))

(def db-spec
  {:dbtype "sqlite"
   :dbname "database.db"})

(def datasource
  (jdbc/get-datasource db-spec))

(defn migrate! []
  (jdbc/execute! datasource
    ["CREATE TABLE IF NOT EXISTS roles (
        id          INTEGER PRIMARY KEY AUTOINCREMENT,
        name        TEXT    UNIQUE NOT NULL,
        description TEXT
      )"])
  (jdbc/execute! datasource
    ["CREATE TABLE IF NOT EXISTS users (
        id          INTEGER PRIMARY KEY AUTOINCREMENT,
        name        TEXT    NOT NULL,
        email       TEXT    UNIQUE NOT NULL,
        password    TEXT    NOT NULL,
        role_id     INTEGER REFERENCES roles(id),
        created_at  DATETIME DEFAULT CURRENT_TIMESTAMP
      )"])
  (jdbc/execute! datasource
    ["CREATE TABLE IF NOT EXISTS permissions (
        id          INTEGER PRIMARY KEY AUTOINCREMENT,
        action      TEXT    NOT NULL,
        model       TEXT    NOT NULL,
        UNIQUE(action, model)
      )"])
      
  (jdbc/execute! datasource
    ["CREATE TABLE IF NOT EXISTS role_permissions (
        role_id       INTEGER NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
        permission_id INTEGER NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
        PRIMARY KEY (role_id, permission_id)
      )"])

  ;; Seed de permissões
  (let [actions ["list" "find" "create" "update" "delete"]
        models  ["users" "roles"]]
    (doseq [m models
            a actions]
      (jdbc/execute! datasource
        ["INSERT OR IGNORE INTO permissions (action, model) VALUES (?, ?)" a m]))))
