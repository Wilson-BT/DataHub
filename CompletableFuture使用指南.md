# CompletableFuture使用指南

## 目录
1. [CompletableFuture简介](#1-completablefuture简介)
2. [创建CompletableFuture](#2-创建completablefuture)
3. [链式调用](#3-链式调用)
4. [组合多个CompletableFuture](#4-组合多个completablefuture)
5. [异常处理](#5-异常处理)
6. [超时处理](#6-超时处理)
7. [自定义线程池](#7-自定义线程池)
8. [实际应用场景](#8-实际应用场景)
9. [最佳实践与注意事项](#9-最佳实践与注意事项)

## 1. CompletableFuture简介

CompletableFuture是Java 8引入的一个强大的异步编程工具，它实现了Future接口并提供了丰富的方法来组合、链接和处理异步计算结果。相比于传统的Future接口，CompletableFuture提供了更多的功能：

- 可以手动完成（不用等待实际的异步任务）
- 支持函数式编程风格
- 提供了丰富的组合和链式操作
- 内置异常处理机制
- 支持回调函数

## 2. 创建CompletableFuture

### 2.1 创建空的CompletableFuture

```java
// 创建一个空的CompletableFuture
CompletableFuture<String> future = new CompletableFuture<>();

// 稍后手动完成
future.complete("操作结果");

// 或者手动异常完成
// future.completeExceptionally(new RuntimeException("操作失败"));
```

### 2.2 使用静态工厂方法创建

```java
// 创建一个已完成的CompletableFuture
CompletableFuture<String> completedFuture = CompletableFuture.completedFuture("已完成的结果");

// 创建一个异步执行的CompletableFuture（有返回值）
CompletableFuture<String> supplyFuture = CompletableFuture.supplyAsync(() -> {
    // 执行一些耗时操作
    try {
        Thread.sleep(1000);
    } catch (InterruptedException e) {
        throw new RuntimeException(e);
    }
    return "异步操作结果";
});

// 创建一个不返回结果的异步CompletableFuture
CompletableFuture<Void> runFuture = CompletableFuture.runAsync(() -> {
    // 执行一些耗时操作，不返回结果
    try {
        Thread.sleep(1000);
        System.out.println("异步操作完成");
    } catch (InterruptedException e) {
        throw new RuntimeException(e);
    }
});
```

## 3. 链式调用

CompletableFuture的强大之处在于它支持链式调用，可以将多个异步操作串联起来。

### 3.1 thenApply - 转换结果

`thenApply`方法接收一个Function，用于将上一步的结果转换为新的结果。

```java
CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> "Hello")
    .thenApply(s -> s + " World")  // 转换结果
    .thenApply(s -> s + "!");      // 再次转换结果

// 输出: Hello World!
System.out.println(future.get());
```

### 3.2 thenAccept - 消费结果

`thenAccept`方法接收一个Consumer，用于消费上一步的结果，但不产生新的结果。

```java
CompletableFuture<Void> future = CompletableFuture.supplyAsync(() -> "Hello World")
    .thenAccept(s -> System.out.println("结果是: " + s));  // 消费结果，不返回新值

// 等待完成
future.join();
```

### 3.3 thenRun - 执行下一步

`thenRun`方法接收一个Runnable，用于在上一步完成后执行一个操作，不使用上一步的结果，也不产生新的结果。

```java
CompletableFuture<Void> future = CompletableFuture.supplyAsync(() -> "Hello World")
    .thenRun(() -> System.out.println("操作完成"));  // 不使用结果，只执行操作

// 等待完成
future.join();
```

### 3.4 thenCompose - 组合CompletableFuture

`thenCompose`方法用于组合两个CompletableFuture，当第一个完成时，将其结果作为参数传递给一个函数，该函数返回另一个CompletableFuture。

```java
CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> "Hello")
    .thenCompose(s -> CompletableFuture.supplyAsync(() -> s + " World"));  // 返回新的CompletableFuture

// 输出: Hello World
System.out.println(future.get());
```

### 3.5 异步版本的链式调用

上述所有方法都有对应的异步版本，以`Async`结尾，如`thenApplyAsync`、`thenAcceptAsync`等。

```java
CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> "Hello")
    .thenApplyAsync(s -> {
        try {
            Thread.sleep(1000);  // 模拟耗时操作
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        return s + " World";
    });
```

## 4. 组合多个CompletableFuture

### 4.1 thenCombine - 组合两个独立的CompletableFuture

`thenCombine`方法用于组合两个独立的CompletableFuture，当两者都完成时，将它们的结果作为参数传递给一个函数。

```java
CompletableFuture<String> future1 = CompletableFuture.supplyAsync(() -> "Hello");
CompletableFuture<String> future2 = CompletableFuture.supplyAsync(() -> "World");

CompletableFuture<String> result = future1.thenCombine(future2, (s1, s2) -> s1 + " " + s2);

// 输出: Hello World
System.out.println(result.get());
```

### 4.2 allOf - 等待所有CompletableFuture完成

`allOf`方法用于等待多个CompletableFuture全部完成。

```java
CompletableFuture<String> future1 = CompletableFuture.supplyAsync(() -> "任务1");
CompletableFuture<String> future2 = CompletableFuture.supplyAsync(() -> "任务2");
CompletableFuture<String> future3 = CompletableFuture.supplyAsync(() -> "任务3");

// 等待所有任务完成
CompletableFuture<Void> allFutures = CompletableFuture.allOf(future1, future2, future3);

// 获取所有结果
CompletableFuture<List<String>> results = allFutures.thenApply(v -> {
    List<String> resultList = new ArrayList<>();
    resultList.add(future1.join());
    resultList.add(future2.join());
    resultList.add(future3.join());
    return resultList;
});

// 输出所有结果
List<String> resultList = results.get();
resultList.forEach(System.out::println);
```

### 4.3 anyOf - 等待任意一个CompletableFuture完成

`anyOf`方法用于等待多个CompletableFuture中的任意一个完成。

```java
CompletableFuture<String> future1 = CompletableFuture.supplyAsync(() -> {
    try {
        Thread.sleep(2000);
        return "任务1";
    } catch (InterruptedException e) {
        throw new RuntimeException(e);
    }
});

CompletableFuture<String> future2 = CompletableFuture.supplyAsync(() -> {
    try {
        Thread.sleep(1000);
        return "任务2";
    } catch (InterruptedException e) {
        throw new RuntimeException(e);
    }
});

CompletableFuture<String> future3 = CompletableFuture.supplyAsync(() -> {
    try {
        Thread.sleep(3000);
        return "任务3";
    } catch (InterruptedException e) {
        throw new RuntimeException(e);
    }
});

CompletableFuture<Object> anyFuture = CompletableFuture.anyOf(future1, future2, future3);

// 输出: 任务2 (因为它最先完成)
System.out.println(anyFuture.get());
```

## 5. 异常处理

### 5.1 exceptionally - 处理异常

`exceptionally`方法用于处理异常，当上一步抛出异常时，会执行该方法提供的函数。

```java
CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
    if (Math.random() > 0.5) {
        throw new RuntimeException("操作失败");
    }
    return "操作成功";
}).exceptionally(ex -> "发生异常: " + ex.getMessage());

// 输出可能是"操作成功"或"发生异常: java.lang.RuntimeException: 操作失败"
System.out.println(future.get());
```

### 5.2 handle - 处理结果或异常

`handle`方法用于处理结果或异常，无论上一步是正常完成还是抛出异常，都会执行该方法提供的函数。

```java
CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
    if (Math.random() > 0.5) {
        throw new RuntimeException("操作失败");
    }
    return "操作成功";
}).handle((result, ex) -> {
    if (ex != null) {
        return "发生异常: " + ex.getMessage();
    } else {
        return "结果是: " + result;
    }
});

// 输出可能是"结果是: 操作成功"或"发生异常: java.lang.RuntimeException: 操作失败"
System.out.println(future.get());
```

### 5.3 whenComplete - 完成时的回调

`whenComplete`方法用于在CompletableFuture完成时执行一个回调函数，无论是正常完成还是异常完成。

```java
CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
    if (Math.random() > 0.5) {
        throw new RuntimeException("操作失败");
    }
    return "操作成功";
}).whenComplete((result, ex) -> {
    if (ex != null) {
        System.out.println("发生异常: " + ex.getMessage());
    } else {
        System.out.println("操作完成: " + result);
    }
});

// 等待完成
future.join();
```

## 6. 超时处理

Java 9及以上版本支持超时处理：

```java
CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
    try {
        Thread.sleep(2000);
    } catch (InterruptedException e) {
        throw new RuntimeException(e);
    }
    return "操作结果";
}).orTimeout(1, TimeUnit.SECONDS)  // 1秒超时
  .exceptionally(ex -> {
      if (ex instanceof TimeoutException) {
          return "操作超时";
      }
      return "其他异常: " + ex.getMessage();
  });

// 输出: 操作超时
System.out.println(future.get());
```

对于Java 8，可以使用`CompletableFuture.completeOnTimeout`方法：

```java
CompletableFuture<String> future = new CompletableFuture<>();

// 启动异步任务
CompletableFuture.runAsync(() -> {
    try {
        Thread.sleep(2000);
        future.complete("操作结果");
    } catch (InterruptedException e) {
        future.completeExceptionally(e);
    }
});

// 设置超时
ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
scheduler.schedule(() -> {
    future.completeExceptionally(new TimeoutException("操作超时"));
}, 1, TimeUnit.SECONDS);

// 等待结果
try {
    System.out.println(future.get());
} catch (ExecutionException e) {
    if (e.getCause() instanceof TimeoutException) {
        System.out.println("操作超时");
    } else {
        System.out.println("其他异常: " + e.getMessage());
    }
}

// 关闭调度器
scheduler.shutdown();
```

## 7. 自定义线程池

默认情况下，CompletableFuture使用`ForkJoinPool.commonPool()`作为执行器，但你可以指定自定义的线程池：

```java
// 创建自定义线程池
ExecutorService executor = Executors.newFixedThreadPool(10);

// 使用自定义线程池执行异步任务
CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
    System.out.println("当前线程: " + Thread.currentThread().getName());
    try {
        Thread.sleep(1000);
    } catch (InterruptedException e) {
        throw new RuntimeException(e);
    }
    return "操作结果";
}, executor);

// 使用自定义线程池执行后续任务
future = future.thenApplyAsync(result -> {
    System.out.println("当前线程: " + Thread.currentThread().getName());
    return result + " - 处理完成";
}, executor);

// 获取结果
System.out.println(future.get());

// 使用完毕后关闭线程池
executor.shutdown();
```

## 8. 实际应用场景

### 8.1 并行执行多个任务并收集结果

```java
public List<ProductInfo> getProductDetails(List<String> productIds) {
    // 为每个产品ID创建一个异步任务
    List<CompletableFuture<ProductInfo>> futures = productIds.stream()
        .map(id -> CompletableFuture.supplyAsync(() -> fetchProductInfo(id)))
        .collect(Collectors.toList());
    
    // 等待所有任务完成并收集结果
    CompletableFuture<List<ProductInfo>> allFutures = CompletableFuture.allOf(
            futures.toArray(new CompletableFuture[0]))
        .thenApply(v -> futures.stream()
            .map(CompletableFuture::join)
            .collect(Collectors.toList()));
    
    try {
        // 获取最终结果
        return allFutures.get(30, TimeUnit.SECONDS);
    } catch (Exception e) {
        throw new RuntimeException("获取产品信息失败", e);
    }
}

private ProductInfo fetchProductInfo(String productId) {
    // 模拟从数据库或API获取产品信息
    try {
        Thread.sleep((long) (Math.random() * 1000));
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
    }
    return new ProductInfo(productId, "产品" + productId, Math.random() * 100);
}

// 产品信息类
class ProductInfo {
    private String id;
    private String name;
    private double price;
    
    public ProductInfo(String id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }
    
    // getter和setter方法
}
```

### 8.2 依赖链式调用

```java
public CompletableFuture<OrderSummary> processOrder(String userId) {
    return CompletableFuture.supplyAsync(() -> getUserDetails(userId))
        .thenCompose(userDetails -> {
            // 获取用户购物车
            return CompletableFuture.supplyAsync(() -> getShoppingCart(userDetails.getCartId()));
        })
        .thenCompose(cart -> {
            // 检查库存
            return CompletableFuture.supplyAsync(() -> checkInventory(cart));
        })
        .thenCompose(inventoryResult -> {
            if (!inventoryResult.isAvailable()) {
                throw new RuntimeException("库存不足");
            }
            // 处理支付
            return CompletableFuture.supplyAsync(() -> processPayment(inventoryResult.getOrderId()));
        })
        .thenApply(paymentResult -> {
            // 生成订单摘要
            return createOrderSummary(paymentResult);
        })
        .exceptionally(ex -> {
            // 处理异常
            logger.error("订单处理失败", ex);
            return new OrderSummary("ERROR", ex.getMessage());
        });
}

// 模拟方法
private UserDetails getUserDetails(String userId) { /* ... */ }
private ShoppingCart getShoppingCart(String cartId) { /* ... */ }
private InventoryResult checkInventory(ShoppingCart cart) { /* ... */ }
private PaymentResult processPayment(String orderId) { /* ... */ }
private OrderSummary createOrderSummary(PaymentResult paymentResult) { /* ... */ }
```

### 8.3 实现超时重试机制

```java
public <T> CompletableFuture<T> withRetry(Supplier<CompletableFuture<T>> supplier, 
                                         int maxRetries, 
                                         long delay, 
                                         TimeUnit unit) {
    CompletableFuture<T> future = new CompletableFuture<>();
    
    // 执行带重试的异步操作
    retryOperation(supplier, maxRetries, delay, unit, future, 0);
    
    return future;
}

private <T> void retryOperation(Supplier<CompletableFuture<T>> supplier,
                              int maxRetries,
                              long delay,
                              TimeUnit unit,
                              CompletableFuture<T> resultFuture,
                              int currentRetry) {
    if (currentRetry > maxRetries) {
        resultFuture.completeExceptionally(
            new RuntimeException("达到最大重试次数: " + maxRetries));
        return;
    }
    
    supplier.get().orTimeout(5, TimeUnit.SECONDS)
        .whenComplete((result, error) -> {
            if (error == null) {
                // 成功完成
                resultFuture.complete(result);
            } else if (error instanceof TimeoutException || error instanceof CompletionException) {
                // 超时或其他异常，进行重试
                System.out.println("操作失败，进行第 " + (currentRetry + 1) + " 次重试");
                
                // 延迟后重试
                ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
                scheduler.schedule(() -> {
                    retryOperation(supplier, maxRetries, delay, unit, resultFuture, currentRetry + 1);
                    scheduler.shutdown();
                }, delay, unit);
            } else {
                // 其他不可恢复的错误
                resultFuture.completeExceptionally(error);
            }
        });
}

// 使用示例
public void exampleUsage() {
    CompletableFuture<String> result = withRetry(
        () -> CompletableFuture.supplyAsync(() -> {
            // 模拟不稳定的操作，有时会超时
            try {
                if (Math.random() < 0.7) {
                    Thread.sleep(10000); // 超过超时时间
                } else {
                    Thread.sleep(1000);
                }
                return "操作成功";
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }),
        3,  // 最大重试3次
        2,  // 每次重试间隔2秒
        TimeUnit.SECONDS
    );
    
    try {
        System.out.println("最终结果: " + result.get());
    } catch (Exception e) {
        System.out.println("操作最终失败: " + e.getMessage());
    }
}
```

### 8.4 实现数据库查询和表视图搜索（基于DataQueryServiceImpl示例）

```java
/**
 * 根据关键词搜索表名
 * 搜索所有catalog下的所有database中的表名，只有表名包含关键词的才挂载到树形结构上
 * 使用CompletableFuture实现database和表/视图查询的异步调用
 */
private List<TreeNode> searchTablesByKeyword(DataSource dataSource, ConnectionParam connectionParam, 
                                           String keyword) throws Exception {
    DbType dbType = DbType.valueOf(dataSource.getType());
    
    // 存储搜索结果的Map结构，按照catalog和database进行组织
    Map<String, Map<String, Map<String, List<TreeNode>>>> resultMap = new ConcurrentHashMap<>();
    
    try {
        // 1. 获取所有catalog
        List<TreeNode> catalogList = queryCatalogList(dbType, connectionParam);
        logger.info("开始全局搜索，共有 {} 个catalog", catalogList.size());
        
        // 2. 使用CompletableFuture的链式调用处理所有catalog
        CompletableFuture<List<TreeNode>> finalResult = CompletableFuture
            .supplyAsync(() -> catalogList, executorService)
            .thenCompose(catalogs -> {
                // 创建所有catalog处理任务
                List<CompletableFuture<String>> catalogTasks = catalogs.stream()
                    .map(catalogNode -> {
                        String catalogName = catalogNode.getLabel();
                        String catalogType = catalogNode.getCatalogType();
                        
                        // 处理单个catalog
                        return CompletableFuture
                            .supplyAsync(() -> {
                                try {
                                    // 3. 获取该catalog下的所有database
                                    return queryDatabaseList(dbType, connectionParam, catalogName);
                                } catch (Exception e) {
                                    logger.error("获取数据库列表失败，catalog: {}", catalogName, e);
                                    return new ArrayList<TreeNode>();
                                }
                            }, executorService)
                            .thenCompose(databaseList -> {
                                logger.info("Catalog [{}] 下有 {} 个database", catalogName, databaseList.size());
                                
                                // 4. 为每个database创建异步任务
                                List<CompletableFuture<String>> dbTasks = databaseList.stream().map(databaseNode -> {
                                        String databaseName = databaseNode.getLabel();
                                        // 处理单个database
                                        return CompletableFuture.supplyAsync(() -> {
                                                try (Connection connection = DataSourceClientProvider.getInstance().getConnection(dbType, connectionParam)) {
                                                    // 5. 查询表
                                                    List<String> matchedTables = searchTables(connection, catalogName, catalogType, databaseName, keyword);
                                                    
                                                    // 6. 查询视图
                                                    List<String> matchedViews = new ArrayList<>();
                                                    if (CatalogType.INTERNAL.getType().equalsIgnoreCase(catalogType)) {
                                                        matchedViews = searchViews(connection, catalogName, databaseName, keyword);
                                                    }
                                                    
                                                    // 返回查询结果
                                                    Map<String, List<String>> result = new HashMap<>();
                                                    result.put("tables", matchedTables);
                                                    result.put("views", matchedViews);
                                                    return result;
                                                } catch (Exception e) {
                                                    logger.error("搜索表和视图失败，catalog: {}, database: {}", catalogName, databaseName, e);
                                                    Map<String, List<String>> emptyResult = new HashMap<>();
                                                    emptyResult.put("tables", new ArrayList<>());
                                                    emptyResult.put("views", new ArrayList<>());
                                                    return emptyResult;
                                                }
                                            }, executorService)
                                            .thenApply(searchResult -> {
                                                List<String> matchedTables = searchResult.get("tables");
                                                List<String> matchedViews = searchResult.get("views");
                                                
                                                // 7. 如果找到了匹配的表或视图，将它们添加到结果Map中
                                                if (!matchedTables.isEmpty() || !matchedViews.isEmpty()) {
                                                    // 为当前catalog创建Map
                                                    resultMap.computeIfAbsent(catalogName, k -> new ConcurrentHashMap<>());
                                                    
                                                    // 为当前database创建Map
                                                    Map<String, Map<String, List<TreeNode>>> databaseMap = resultMap.get(catalogName);
                                                    databaseMap.computeIfAbsent(databaseName, k -> new ConcurrentHashMap<>());
                                                    
                                                    // 创建表和视图的列表
                                                    Map<String, List<TreeNode>> categoryMap = databaseMap.get(databaseName);
                                                    
                                                    // 处理表
                                                    if (!matchedTables.isEmpty()) {
                                                        List<TreeNode> tables = matchedTables.stream()
                                                            .map(tableName -> TreeNode.createTableNode(catalogName, databaseName, catalogType, tableName))
                                                            .collect(Collectors.toList());
                                                        categoryMap.put("table", tables);
                                                    }
                                                    
                                                    // 处理视图
                                                    if (!matchedViews.isEmpty()) {
                                                        List<TreeNode> views = matchedViews.stream()
                                                            .map(viewName -> TreeNode.createViewNode(catalogName, databaseName, catalogType, viewName))
                                                            .collect(Collectors.toList());
                                                        categoryMap.put("view", views);
                                                    }
                                                }
                                                
                                                return databaseName; // 返回数据库名称，表示处理完成
                                            });
                                    })
                                    .collect(Collectors.toList());
                                
                                // 将所有database任务组合成一个CompletableFuture
                                return CompletableFuture.allOf(dbTasks.toArray(new CompletableFuture[0]))
                                    .thenApply(v -> catalogName); // 返回catalog名称，表示处理完成
                            });
                    })
                    .collect(Collectors.toList());
                
                // 等待所有catalog任务完成，然后构建树形结构
                return CompletableFuture.allOf(catalogTasks.toArray(new CompletableFuture[0]))
                    .thenApply(v -> buildTreeFromResultMap(resultMap));
            });
        
        // 获取最终结果
        return finalResult.get();
        
    } catch (Exception e) {
        logger.error("搜索表名时出错", e);
        throw e;
    }
}
```

## 9. 最佳实践与注意事项

### 9.1 避免阻塞操作

在CompletableFuture的执行链中避免使用阻塞操作，如`join()`或`get()`，这会降低异步处理的效率。

```java
// 不推荐
CompletableFuture<String> future1 = CompletableFuture.supplyAsync(() -> "Hello");
String result = future1.join();  // 阻塞操作
CompletableFuture<String> future2 = CompletableFuture.supplyAsync(() -> result + " World");

// 推荐
CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> "Hello")
    .thenCompose(s -> CompletableFuture.supplyAsync(() -> s + " World"));
```

### 9.2 异常处理

始终添加异常处理，避免异常被吞噬。

```java
CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
    // 可能抛出异常的代码
    if (Math.random() > 0.5) {
        throw new RuntimeException("操作失败");
    }
    return "操作成功";
})
.exceptionally(ex -> {
    logger.error("处理异常", ex);
    return "发生异常: " + ex.getMessage();
})
.whenComplete((result, ex) -> {
    if (ex != null) {
        logger.error("操作失败", ex);
    } else {
        logger.info("操作成功: {}", result);
    }
});
```

### 9.3 资源管理

如果使用自定义线程池，记得在应用程序结束时关闭它。

```java
ExecutorService executor = Executors.newFixedThreadPool(10);

try {
    // 使用executor执行异步任务
    CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> "Hello", executor);
    // ...
} finally {
    // 关闭线程池
    executor.shutdown();