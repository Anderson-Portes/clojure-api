(ns clojure-api.routes.user
  (:require [compojure.core :refer [defroutes GET POST PUT DELETE]]
            [ring.util.response :refer [response not-found]]
            [clojure-api.controllers.user :as user-ctrl]
            [clojure-api.auth :refer [wrap-rbac]]))

(defroutes user-routes
  (GET "/users" req
    ((wrap-rbac
       (fn [_]
         (let [result (user-ctrl/get-all-users)]
           {:status (:status result)
            :body   (:body result)}))
       "list" "users") req))

  (GET "/users/:id" [id :as req]
    ((wrap-rbac
       (fn [_]
         (let [result (user-ctrl/get-user-by-id id)]
           {:status (:status result)
            :body   (:body result)}))
       "find" "users") req))

  (POST "/users" req
    ((wrap-rbac
       (fn [_]
         (let [result (user-ctrl/create-user! (:body req))]
           {:status (:status result)
            :body   (:body result)}))
       "create" "users") req))

  (PUT "/users/:id" [id :as req]
    ((wrap-rbac
       (fn [_]
         (let [result (user-ctrl/update-user! id (:body req))]
           {:status (:status result)
            :body   (:body result)}))
       "update" "users") req))

  (DELETE "/users/:id" [id :as req]
    ((wrap-rbac
       (fn [_]
         (let [result (user-ctrl/delete-user! id)]
           {:status (:status result)
            :body   (:body result)}))
       "delete" "users") req)))
