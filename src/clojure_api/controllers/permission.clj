(ns clojure-api.controllers.permission
  (:require [clojure-api.models.permission :as perm-model]))

(defn get-all-permissions []
  {:status 200
   :body {:permissions (perm-model/find-all)}})
