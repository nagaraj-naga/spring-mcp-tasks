db = db.getSiblingDB(process.env.MONGO_DB);
db.createUser({
  user: process.env.MONGO_USER,
  pwd:  process.env.MONGO_PASS,
  roles: [{ role: "readWrite", db: process.env.MONGO_DB }]
});
db.createCollection("tasks");
db.tasks.createIndex({ ownerId: 1 });
db.tasks.createIndex({ ownerId: 1, status: 1 });
print("MongoDB initialized: db=" + process.env.MONGO_DB + " user=" + process.env.MONGO_USER);
