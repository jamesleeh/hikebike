# Trail & Tandem

A small server-rendered bike ride and hike journal for Apache Tomcat 11. The app stores workout records in DynamoDB and workout images in a private S3 bucket.

## Requirements

- Java 17 or newer
- Maven 3.9+
- Apache Tomcat 11
- An AWS identity with access to the configured DynamoDB table and S3 bucket

## DynamoDB table

Create a table named `HikeBikeWorkouts` (or set `DYNAMODB_TABLE`) with string partition key `year` and string sort key `id`. The app queries all records for a selected year and sorts them newest first. No secondary index is required.

Example AWS CLI command:

```sh
aws dynamodb create-table \
  --table-name HikeBikeWorkouts \
  --attribute-definitions AttributeName=year,AttributeType=S AttributeName=id,AttributeType=S \
  --key-schema AttributeName=year,KeyType=HASH AttributeName=id,KeyType=RANGE \
  --billing-mode PAY_PER_REQUEST
```

## AWS configuration

Set these environment variables for the Tomcat process:

```sh
export AWS_REGION=us-east-1
export DYNAMODB_TABLE=HikeBikeWorkouts
export S3_BUCKET=your-private-workout-photos-bucket
```

AWS credentials use the standard AWS SDK for Java v2 credential provider chain (for example, an instance/task role or the local shared credentials file). The app uploads images with generated object keys and uses 30-minute signed URLs to display them. No public bucket access is needed.

The app identity needs DynamoDB `GetItem`, `PutItem`, and `Query` on the table, plus S3 `PutObject` and `GetObject` on the bucket (the latter is needed when users open a workout photo).

## Build and deploy

```sh
mvn package
cp target/hike-bike.war "$CATALINA_BASE/webapps/"
```

Open `http://localhost:8080/hike-bike/workouts`. The journal opens on 2027. Each entry's year is taken from its workout date.
