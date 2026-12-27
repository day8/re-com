(ns re-com.bar-tabs-test
  "Regression for #384: :tooltip-fn is documented as tab -> string | hiccup and
   was called with the tab's id, so a function reading keys from its argument
   (:tooltip-fn :hint) got nil and no tooltip was shown. The tab itself is passed
   again, as id-fn and label-fn already receive it.
   Same hiccup-walk technique as re-com.checkbox-test; no DOM required."
  (:require
   [cljs.test :refer-macros [is deftest testing]]
   [re-com.bar-tabs :as-alias bt]
   [re-com.bar-tabs :refer [horizontal-bar-tabs]]))

(defn find-parts
  "Walk a part-rendered hiccup tree (parts are [impl-fn props] vectors whose
   props carry :part) for the props maps of every part k, in document order."
  [x k]
  (cond
    (and (vector? x)
         (map? (second x))
         (= k (:part (second x))))
    [(second x)]

    (or (vector? x) (seq? x))
    (mapcat #(find-parts % k) x)

    (map? x)
    (mapcat #(find-parts % k) (vals x))

    :else nil))

(defn render-tree [& {:as args}]
  (let [render (horizontal-bar-tabs)]
    (apply render (mapcat identity
                          (merge {:model     1
                                  :on-change identity}
                                 args)))))

(def tabs
  [{:id 1 :label "one" :hint "First"}
   {:id 2 :label "two" :hint "Second"}])

(defn tooltip-labels [tree]
  (mapv :label (find-parts tree ::bt/tooltip)))

(deftest tooltip-fn-is-called-with-the-tab
  (testing "a keyword :tooltip-fn reads the tab's key"
    (is (= ["First" "Second"]
           (tooltip-labels (render-tree :tabs tabs :tooltip-fn :hint)))))
  (testing "a function :tooltip-fn receives the whole tab"
    (is (= ["one:First" "two:Second"]
           (tooltip-labels
            (render-tree :tabs       tabs
                         :tooltip-fn #(str (:label %) ":" (:hint %))))))))

(deftest no-tooltip-without-tooltip-fn
  (is (empty? (find-parts (render-tree :tabs tabs) ::bt/tooltip))))
