<body>
    <h2>Dear ${name}</h2>
    <#if isIncrease == "1">
        <p>Your order has been ${OrderStatus} at ${updatedTime} </p>
        <a href="${link}">Please press this link to register schedule</a>
    <#else>
        <p>Your order has been cancelled at ${updatedTime} </p>
    </#if>
    <p></p>
    <p>Thanks and best regards.</p>
</body>