(ns clojure-api.routes.auth
  (:require [compojure.core :refer [defroutes POST]]
            [clojure-api.controllers.auth :as auth-ctrl]))

(defroutes auth-routes
  (POST "/login" req
    (let [result (auth-ctrl/login! (:body req))]
      {:status (:status result)
       :body   (:body result)})))
