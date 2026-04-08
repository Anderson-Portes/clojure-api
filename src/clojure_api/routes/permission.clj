(ns clojure-api.routes.permission
  (:require [compojure.core :refer [defroutes GET]]
            [clojure-api.controllers.permission :as perm-ctrl]
            [clojure-api.auth :refer [wrap-rbac]]))

(defroutes permission-routes
  (GET "/permissions" req
    ((wrap-rbac
       (fn [_]
         (let [result (perm-ctrl/get-all-permissions)]
           {:status (:status result)
            :body   (:body result)}))
       "list" "permissions") req)))
