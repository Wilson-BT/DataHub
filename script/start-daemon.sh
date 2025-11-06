#!/bin/bash

usage="Usage: start-daemon.sh (start|stop|status)"

# 如果没有参数，show usage
if [ $# -lt 1 ]; then
  echo $usage
  exit 1
fi

startStop=$1
command="datahub-api"
MAIN_CLASS="com.dpline.api.DataHubServer"

echo "Begin $startStop $command......"
JAVA_PATH=`which java`
BIN_DIR=$(cd `dirname $0`;pwd)
DATAHUB_HOME=`cd "$BIN_DIR/..";pwd`
DATAHUB_CONF=${DATAHUB_HOME}/conf
DATAHUB_LIB=${DATAHUB_HOME}/lib
DATAHUB_LOG=${DATAHUB_HOME}/logs

if [ ! -d "$DATAHUB_LOG" ]; then
  mkdir $DATAHUB_LOG
fi
export APP_HOME=$DATAHUB_HOME

# 检查应用你是否在运行
function is_exist() {
  PID=$(ps -ef |grep $1 |grep -v grep |awk '{print $2}')
  if [ -z "${PID}" ]; then
    return 1
  else
    return 0
  fi
}
LOG_BACK=$DATAHUB_CONF/logback-api.xml
ACTIVE_FILE="api_prd"
JAVA_OPS="-Xms2g -Xmx2g -Xmn1g -XX:+PrintGCDetails -Xloggc:${DATAHUB_LOG}/api-gc.log -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=dump.hprof"
MAIN_CLASS="com.dpline.api.DataHubServer"

case $startStop in
  (start)
    is_exist ${MAIN_CLASS}
    if [ $? -eq "0" ]; then
      echo "$command is already running, PID=${PID}"
    else
      echo "starting $command, logging to ${DATAHUB_LOG}"
      echo "nohup ${JAVA_PATH} -server -DAPP_HOME=${DATAHUB_HOME} -Duser.timezone=GMT+8 -Dspring.profiles.active=${ACTIVE_FILE} -Dlogging.config=${LOG_BACK} ${JAVA_OPS} -cp ${DATAHUB_CONF}:${DATAHUB_LIB}/* ${MAIN_CLASS} > /dev/null 2>&1 &"
      nohup ${JAVA_PATH} -server -DAPP_HOME=${DATAHUB_HOME} -Duser.timezone=GMT+8 -Dspring.profiles.active=${ACTIVE_FILE} -Dlogging.config=${LOG_BACK} ${JAVA_OPS} -cp ${DATAHUB_CONF}:${DATAHUB_LIB}/* ${MAIN_CLASS} > /dev/null 2>&1 &
    fi
  ;;
  (stop)
    PID=$(ps -ef |grep ${MAIN_CLASS} |grep -v grep |awk '{print $2}')
    # -z "${pid}"判断pid是否存在，如果不存在返回1，存在返回0
    if [ -n "${PID}" ]; then
      echo "stop $command"
      kill -9 ${PID}
    else
      echo no $command to stop
    fi
  ;;
  (status)
    serverCount=`ps -ef | grep ${MAIN_CLASS} | grep -v grep | wc -l`
    state="STOP"
    state="[ \033[1;31m $state \033[0m ]"
    if [[ $serverCount -gt 0 ]]; then
      state="RUNNING"
      state="[ \033[1;32m $state \033[0m ]"
    fi
    echo -e "$command  $state"
    ;;
  (*)
    echo $usage
    exit 1
    ;;
esac


echo "End $startStop $command."