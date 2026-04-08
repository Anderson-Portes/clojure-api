(ns clojure-api.routes.role
  (:require [compojure.core :refer [defroutes GET POST PUT DELETE]]
            [clojure-api.controllers.role :as role-ctrl]
            [clojure-api.auth :refer [wrap-rbac]]))

(defroutes role-routes
  (GET "/roles" req
    ((wrap-rbac
       (fn [_]
         (let [result (role-ctrl/get-all-roles)]
           {:status (:status result)
            :body   (:body result)}))
       "list" "roles") req))

  (GET "/roles/:id" [id :as req]
    ((wrap-rbac
       (fn [_]
         (let [result (role-ctrl/get-role-by-id id)]
           {:status (:status result)
            :body   (:body result)}))
       "find" "roles") req))

  (POST "/roles" req
    ((wrap-rbac
       (fn [_]
         (let [result (role-ctrl/create-role! (:body req))]
           {:status (:status result)
            :body   (:body result)}))
       "create" "roles") req))

  (PUT "/roles/:id" [id :as req]
    ((wrap-rbac
       (fn [_]
         (let [result (role-ctrl/update-role! id (:body req))]
           {:status (:status result)
            :body   (:body result)}))
       "update" "roles") req))

  (DELETE "/roles/:id" [id :as req]
    ((wrap-rbac
       (fn [_]
         (let [result (role-ctrl/delete-role! id)]
           {:status (:status result)
            :body   (:body result)}))
       "delete" "roles") req)))
