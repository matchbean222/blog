### 子查询
```mysql
select * 
from products
where unit_price > (
    select unit_price
    from products
    where products_id = 3
    )
    
select * 
from employees
where salary > (
    select avg(salary)
    from employees
    )
```

### IN 运算符
```mysql
-- Find the products that have never been ordered
select * 
from products
where product_id not in (select distinct product_id
                         from order_items)
```

### 子查询 和 连接对比
#### 自己判断

### ALL 关键字

