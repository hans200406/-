<template>
  <div class="course-detail-page">
    <!-- 顶部导航栏 -->
    <div class="detail-header">
      <el-button icon="el-icon-arrow-left" @click="goBack">返回</el-button>
      <span class="header-title">{{ courseInfo.courseName || '课程详情' }}</span>
    </div>

    <!-- Tab 标签 -->
    <el-tabs v-model="activeTab" class="detail-tabs" @tab-click="onTabClick">
      <!-- 任务 Tab（签到） -->
      <el-tab-pane label="任务" name="task">
        <div class="tab-content">
          <el-table :data="checkinList" v-loading="checkinLoading" border size="small" v-if="checkinList.length > 0">
            <el-table-column prop="title" label="签到标题"></el-table-column>
            <el-table-column prop="checkin_type" label="签到方式" width="150">
              <template slot-scope="scope">
                {{ checkinTypeLabel[scope.row.checkin_type] || scope.row.checkin_type }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80">
              <template slot-scope="scope">
                <el-tag :type="scope.row.status === 'active' ? 'success' : 'info'" size="small">
                  {{ scope.row.status === 'active' ? '进行中' : '已关闭' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="剩余时间" width="120">
              <template slot-scope="scope">
                <template v-if="scope.row.end_time">
                  <span v-if="!scope.row.is_ended" style="color: #67C23A;">
                    {{ getRemainingTime(scope.row.end_time) }}
                  </span>
                  <span v-else style="color: #909399;">已结束</span>
                </template>
                <span v-else style="color: #909399;">不限时</span>
              </template>
            </el-table-column>
            <el-table-column prop="created_at" label="发布时间" width="160"></el-table-column>
            <el-table-column label="我的签到" width="160">
              <template slot-scope="scope">
                <template v-if="checkinStatusMap[scope.row.id]">
                  <el-tag v-if="checkinStatusMap[scope.row.id] === 'present'" type="success" size="small">
                    出勤 {{ checkinTimeMap[scope.row.id] }}
                  </el-tag>
                  <el-tag v-else-if="checkinStatusMap[scope.row.id] === 'late'" type="warning" size="small">
                    迟到 {{ checkinTimeMap[scope.row.id] }}
                  </el-tag>
                  <el-tag v-else-if="checkinStatusMap[scope.row.id] === 'early_leave'" type="warning" size="small">
                    早退 {{ checkinTimeMap[scope.row.id] }}
                  </el-tag>
                  <el-tag v-else-if="checkinStatusMap[scope.row.id] === 'absent'" type="danger" size="small">
                    旷课
                  </el-tag>
                  <el-tag v-else type="success" size="small">
                    已签到 {{ checkinTimeMap[scope.row.id] }}
                  </el-tag>
                </template>
                <el-button v-else-if="!scope.row.is_ended"
                  type="primary" size="small" @click="startCheckin(scope.row)">签到</el-button>
                <el-button v-else-if="scope.row.allow_makeup === 1"
                  type="warning" size="small" @click="startCheckin(scope.row)">补签</el-button>
                <el-tag v-else type="info" size="small">已结束</el-tag>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-else description="暂无签到"></el-empty>
        </div>
      </el-tab-pane>

      <!-- 作业 Tab -->
      <el-tab-pane label="作业" name="homework">
        <div class="tab-content">
          <el-table :data="homeworkList" v-loading="homeworkLoading" border size="small" v-if="homeworkList.length > 0">
            <el-table-column prop="title" label="作业标题"></el-table-column>
            <el-table-column prop="content" label="作业内容" show-overflow-tooltip></el-table-column>
            <el-table-column label="附件" width="100">
              <template slot-scope="scope">
                <a v-if="scope.row.file_url" :href="scope.row.file_url" target="_blank" style="color: #409EFF;">下载</a>
                <span v-else style="color: #ccc;">无</span>
              </template>
            </el-table-column>
            <el-table-column prop="deadline" label="截止时间" width="180"></el-table-column>
            <el-table-column prop="created_at" label="发布时间" width="180"></el-table-column>
            <el-table-column label="提交状态" width="100">
              <template slot-scope="scope">
                <template v-if="submissionInfoMap[scope.row.id]">
                  <el-tag v-if="submissionInfoMap[scope.row.id].status === 'graded'" type="success" size="small">已评分</el-tag>
                  <el-tag v-else-if="submissionInfoMap[scope.row.id].status === 'returned'" type="warning" size="small">已打回</el-tag>
                  <el-tag v-else type="primary" size="small">已提交</el-tag>
                </template>
                <el-tag v-else type="info" size="small">未提交</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180">
              <template slot-scope="scope">
                <template v-if="submissionInfoMap[scope.row.id]">
                  <el-button type="text" size="small" @click="viewSubmission(scope.row)">查看详情</el-button>
                  <el-button v-if="submissionInfoMap[scope.row.id].status === 'returned'" type="text" size="small" @click="openSubmitHomework(scope.row)">重新提交</el-button>
                </template>
                <el-button v-else type="primary" size="small" @click="openSubmitHomework(scope.row)">提交</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-else description="暂无作业"></el-empty>
        </div>
      </el-tab-pane>

      <!-- 考试 Tab -->
      <el-tab-pane label="考试" name="exam">
        <div class="tab-content">
          <el-table :data="examList" v-loading="examLoading" border size="small" v-if="examList.length > 0">
            <el-table-column prop="title" label="考试标题"></el-table-column>
            <el-table-column prop="content" label="考试说明" show-overflow-tooltip></el-table-column>
            <el-table-column prop="exam_date" label="考试时间" width="180"></el-table-column>
            <el-table-column prop="duration" label="时长(分钟)" width="100"></el-table-column>
            <el-table-column prop="created_at" label="发布时间" width="180"></el-table-column>
          </el-table>
          <el-empty v-else description="暂无考试"></el-empty>
        </div>
      </el-tab-pane>

      <!-- 讨论 Tab -->
      <el-tab-pane label="讨论" name="discussion">
        <div class="tab-content">
          <el-table :data="discussionList" v-loading="discussionLoading" border size="small" v-if="discussionList.length > 0">
            <el-table-column prop="title" label="讨论标题"></el-table-column>
            <el-table-column prop="content" label="讨论内容" show-overflow-tooltip></el-table-column>
            <el-table-column prop="created_at" label="发布时间" width="180"></el-table-column>
          </el-table>
          <el-empty v-else description="暂无讨论"></el-empty>
        </div>
      </el-tab-pane>

      <!-- 章节 Tab -->
      <el-tab-pane label="章节" name="chapter">
        <div class="tab-content">
          <el-empty description="暂无章节"></el-empty>
        </div>
      </el-tab-pane>

      <!-- 更多 Tab -->
      <el-tab-pane label="更多" name="more">
        <div class="tab-content more-section">
          <h4>课程信息</h4>
          <div class="info-list">
            <div class="info-item"><label>授课教师</label><span>{{ courseInfo.teacherName || '-' }}</span></div>
            <div class="info-item"><label>班级</label><span>{{ courseInfo.className || '-' }}</span></div>
            <div class="info-item"><label>学期</label><span>{{ courseInfo.semesterName || '-' }}</span></div>
            <div class="info-item"><label>教学周</label><span>{{ courseInfo.weekRange || '-' }}</span></div>
            <div class="info-item"><label>上课时间</label><span>{{ weekLabel }} {{ courseInfo.sectionName || '' }}</span></div>
            <div class="info-item"><label>教室</label><span>{{ courseInfo.roomNumber || '-' }} {{ courseInfo.buildingName || '' }}</span></div>
          </div>

          <el-divider></el-divider>

          <h4>操作</h4>
          <el-button type="danger" plain size="small" @click="leaveCourse">退出课程</el-button>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 二维码签到弹窗 -->
    <el-dialog title="二维码签到" :visible.sync="qrcodeCheckinVisible" width="400px">
      <div style="text-align: center;">
        <p>请扫描教师展示的二维码完成签到</p>
        <p style="color: #909399; font-size: 13px;">确认后即完成签到</p>
      </div>
      <div slot="footer">
        <el-button @click="qrcodeCheckinVisible = false">取消</el-button>
        <el-button type="primary" @click="submitQrcodeCheckin" :loading="checkinSubmitting">确认签到</el-button>
      </div>
    </el-dialog>

    <!-- 签到码签到弹窗 -->
    <el-dialog title="签到码签到" :visible.sync="codeCheckinVisible" width="400px">
      <el-form label-width="90px">
        <el-form-item label="签到码">
          <el-input v-model="codeInput" placeholder="请输入4位签到码" maxlength="4" style="width: 200px;"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="codeCheckinVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCodeCheckin" :loading="checkinSubmitting">提交</el-button>
      </div>
    </el-dialog>

    <!-- 拍照签到弹窗 -->
    <el-dialog title="拍照签到" :visible.sync="photoCheckinVisible" width="450px">
      <div style="text-align: center;">
        <el-upload
          ref="photoUpload"
          :action="$httpUrl + '/api/upload'"
          :on-success="onPhotoUploadSuccess"
          :on-error="onPhotoUploadError"
          :auto-upload="true"
          :show-file-list="false"
          accept="image/*"
          style="margin-bottom: 12px;">
          <div v-if="!photoUrl" style="width: 200px; height: 200px; border: 2px dashed #DCDFE6; border-radius: 8px; display: flex; flex-direction: column; align-items: center; justify-content: center; cursor: pointer;">
            <i class="el-icon-camera" style="font-size: 40px; color: #C0C4CC;"></i>
            <p style="color: #C0C4CC; margin-top: 8px;">点击拍照或选择图片</p>
          </div>
          <img v-else :src="$httpUrl + photoUrl" style="width: 200px; height: 200px; object-fit: cover; border-radius: 8px;" />
        </el-upload>
        <p v-if="photoUrl" style="color: #67C23A; font-size: 13px;">照片已上传，点击下方"提交签到"</p>
      </div>
      <div slot="footer">
        <el-button @click="cancelPhotoCheckin">取消</el-button>
        <el-button type="primary" @click="submitPhotoCheckin" :loading="checkinSubmitting" :disabled="!photoUrl">提交签到</el-button>
      </div>
    </el-dialog>

    <!-- 手势签到弹窗 -->
    <el-dialog title="手势签到" :visible.sync="gestureCheckinVisible" width="450px">
      <div style="text-align: center;">
        <p style="color: #606266; margin-bottom: 8px;">请画出教师设定的手势图案</p>
        <div class="gesture-grid" @mousedown.prevent="startGesture" @mousemove.prevent="moveGesture" @mouseup="endGesture" @mouseleave="endGesture">
          <svg class="gesture-svg" width="200" height="200">
            <line v-for="(line, i) in gestureLines" :key="'l'+i"
              :x1="line.x1" :y1="line.y1" :x2="line.x2" :y2="line.y2"
              stroke="#409EFF" stroke-width="4" stroke-linecap="round"/>
            <circle v-for="(dot, i) in gestureDots" :key="'d'+i"
              :cx="dot.cx" :cy="dot.cy" r="16"
              :fill="dot.active ? '#409EFF' : '#E4E7ED'"
              :stroke="dot.active ? '#337ECC' : '#C0C4CC'" stroke-width="2"/>
            <text v-for="(dot, i) in gestureDots" :key="'t'+i"
              :x="dot.cx" :y="dot.cy + 5" text-anchor="middle" font-size="12"
              :fill="dot.active ? '#fff' : '#909399'">{{ i + 1 }}</text>
          </svg>
        </div>
        <p style="color: #909399; font-size: 13px; margin-top: 8px;">
          当前手势: {{ gestureInput || '请依次点击圆点画出图案' }}
        </p>
        <el-button size="small" @click="resetGesture" v-if="gestureInput">重置</el-button>
      </div>
      <div slot="footer">
        <el-button @click="cancelGestureCheckin">取消</el-button>
        <el-button type="primary" @click="submitGestureCheckin" :loading="checkinSubmitting" :disabled="!gestureInput">提交签到</el-button>
      </div>
    </el-dialog>

    <!-- 提交作业弹窗 -->
    <el-dialog title="提交作业" :visible.sync="submitHomeworkDialogVisible" width="500px">
      <el-form label-width="90px">
        <el-form-item label="作业标题">
          <span>{{ currentHomework.title }}</span>
        </el-form-item>
        <el-form-item label="提交内容">
          <el-input type="textarea" v-model="submitForm.content" placeholder="请输入提交内容" :rows="4"></el-input>
        </el-form-item>
        <el-form-item label="上传附件">
          <el-upload
            :action="$httpUrl + '/api/upload'"
            :on-success="handleSubmitFileUpload"
            :on-remove="handleSubmitFileRemove"
            :file-list="submitFileList"
            :limit="1"
            list-type="text">
            <el-button size="small" type="primary">上传附件</el-button>
            <span style="margin-left: 10px; color: #909399; font-size: 12px;">可选</span>
          </el-upload>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="submitHomeworkDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="doSubmitHomework">提交</el-button>
      </div>
    </el-dialog>

    <!-- 查看提交详情弹窗 -->
    <el-dialog title="提交详情" :visible.sync="submissionDetailDialogVisible" width="500px">
      <el-form label-width="90px">
        <el-form-item label="作业标题">
          <span>{{ currentHomework.title }}</span>
        </el-form-item>
        <el-form-item label="提交内容">
          <div style="white-space: pre-wrap; color: #303133;">{{ currentSubmissionDetail.content || '无' }}</div>
        </el-form-item>
        <el-form-item label="提交附件">
          <a v-if="currentSubmissionDetail.file_url" :href="currentSubmissionDetail.file_url" target="_blank" style="color: #409EFF;">下载查看</a>
          <span v-else style="color: #ccc;">无</span>
        </el-form-item>
        <el-form-item label="提交时间">
          <span>{{ currentSubmissionDetail.submitted_at }}</span>
        </el-form-item>
        <el-form-item v-if="currentSubmissionDetail.status === 'graded'" label="分数">
          <span style="color: #67C23A; font-weight: bold;">{{ currentSubmissionDetail.score }}</span>
        </el-form-item>
        <el-form-item v-if="currentSubmissionDetail.comment" label="评语/原因">
          <div style="white-space: pre-wrap; color: #303133;">{{ currentSubmissionDetail.comment }}</div>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="submissionDetailDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'StudentCourseDetailPage',
  data() {
    return {
      activeTab: 'task',
      courseId: null,
      currentUser: null,
      courseInfo: {},
      weekDays: [
        { value: 1, label: '周一' }, { value: 2, label: '周二' }, { value: 3, label: '周三' },
        { value: 4, label: '周四' }, { value: 5, label: '周五' }, { value: 6, label: '周六' }, { value: 7, label: '周日' }
      ],
      // 签到
      checkinList: [],
      checkinLoading: false,
      checkinTypeLabel: { qrcode: '二维码签到', photo: '拍照签到', gesture: '手势签到', code: '四位数签到码签到' },
      checkinStatusMap: {},
      checkinTimeMap: {},
      // 签到参与
      checkinSubmitting: false,
      currentCheckinRow: null,
      // 二维码签到
      qrcodeCheckinVisible: false,
      // 签到码签到
      codeCheckinVisible: false,
      codeInput: '',
      // 拍照签到
      photoCheckinVisible: false,
      photoUrl: '',
      // 手势签到
      gestureCheckinVisible: false,
      gestureInput: '',
      gestureDots: [],
      gestureLines: [],
      gesturePoints: [],
      isDrawing: false,
      // 作业
      homeworkList: [], homeworkLoading: false, submissionInfoMap: {},
      submitHomeworkDialogVisible: false,
      currentHomework: {},
      submitForm: { content: '', fileUrl: '' },
      submitFileList: [],
      submissionDetailDialogVisible: false,
      currentSubmissionDetail: {},
      // 考试
      examList: [], examLoading: false,
      // 讨论
      discussionList: [], discussionLoading: false,
      // 懒加载
      loadedTabs: {}
    }
  },
  computed: {
    weekLabel() {
      if (this.courseInfo && this.courseInfo.weekday) {
        const day = this.weekDays.find(d => d.value === this.courseInfo.weekday)
        return day ? day.label : ''
      }
      return ''
    }
  },
  mounted() {
    this.courseId = this.$route.params.id
    this.courseType = this.$route.params.type || 'centralized'
    this.loadCurrentUser()
    this.loadCourseInfo().then(() => {
      this.loadCheckinList()
    })
    this.initGestureDots()
  },
  methods: {
    loadCurrentUser() {
      const userStr = sessionStorage.getItem('CurUser')
      if (userStr) {
        try { this.currentUser = JSON.parse(userStr) } catch (e) { console.error('解析用户信息失败', e) }
      }
    },
    loadCourseInfo() {
      return new Promise((resolve) => {
        if (!this.courseId) { resolve(); return }
        this.$axios.get(this.$httpUrl + '/schedule/courseDetail', {
          params: { type: this.courseType, scheduleId: this.courseId }
        }).then(res => {
          if (res.data && res.data.code === 0 && res.data.data) {
            this.courseInfo = res.data.data
            console.log('[StudentCourseDetail] 课程信息:', {
              id: this.courseInfo.id, name: this.courseInfo.courseName,
              scheduleType: this.courseInfo.scheduleType, type: this.courseInfo.type
            })
          } else {
            console.warn('[StudentCourseDetail] 未找到课程 type=', this.courseType, 'id=', this.courseId)
          }
          resolve()
        }).catch(err => {
          console.error('[StudentCourseDetail] loadCourseInfo失败:', err)
          resolve()
        })
      })
    },
    goBack() { this.$router.back() },

    // ==================== Tab 切换懒加载 ====================
    onTabClick(tab) {
      const name = tab.name
      if (this.loadedTabs[name]) return
      this.loadedTabs[name] = true
      switch (name) {
        case 'homework': this.loadHomeworkList(); break
        case 'exam': this.loadExamList(); break
        case 'discussion': this.loadDiscussionList(); break
      }
    },

    // ==================== 手势组件 ====================
    initGestureDots() {
      const pos = [55, 100, 145]
      this.gestureDots = []
      for (let r = 0; r < 3; r++) {
        for (let c = 0; c < 3; c++) {
          this.gestureDots.push({ cx: pos[c], cy: pos[r], active: false })
        }
      }
    },
    startGesture(e) {
      this.isDrawing = true
      this.gesturePoints = []
      this.gestureLines = []
      this.gestureDots.forEach(d => d.active = false)
      this.addGesturePoint(e)
    },
    moveGesture(e) { if (!this.isDrawing) return; this.addGesturePoint(e) },
    addGesturePoint(e) {
      const svg = e.currentTarget
      const rect = svg.getBoundingClientRect()
      const mx = e.clientX - rect.left
      const my = e.clientY - rect.top
      for (let i = 0; i < this.gestureDots.length; i++) {
        const d = this.gestureDots[i]
        const dist = Math.sqrt((mx - d.cx) ** 2 + (my - d.cy) ** 2)
        if (dist < 24 && !d.active) {
          d.active = true
          this.gesturePoints.push(i + 1)
          if (this.gesturePoints.length > 1) {
            const prev = this.gesturePoints[this.gesturePoints.length - 2] - 1
            this.gestureLines.push({ x1: this.gestureDots[prev].cx, y1: this.gestureDots[prev].cy, x2: d.cx, y2: d.cy })
          }
          break
        }
      }
    },
    endGesture() {
      if (!this.isDrawing) return
      this.isDrawing = false
      this.gestureInput = this.gesturePoints.join('')
    },
    resetGesture() {
      this.gestureInput = ''
      this.gesturePoints = []
      this.gestureLines = []
      this.gestureDots.forEach(d => d.active = false)
    },
    cancelGestureCheckin() {
      this.gestureCheckinVisible = false
      this.gestureInput = ''
      this.gesturePoints = []
      this.gestureLines = []
      this.gestureDots.forEach(d => d.active = false)
      this.isDrawing = false
    },

    // ==================== 签到 ====================
    loadCheckinList() {
      this.checkinLoading = true
      const params = { scheduleId: this.courseId, scheduleType: this.courseInfo?.scheduleType || this.courseInfo?.type || 'centralized' }
      console.log('[StudentDetail] loadCheckinList params:', params)
      this.$axios.get(this.$httpUrl + '/courseActivity/checkin/list', { params }).then(res => {
        console.log('[StudentDetail] checkinList响应:', res.data)
        let list = []
        if (res.data && res.data.code === 0) {
          list = res.data.data || []
        } else if (Array.isArray(res.data)) {
          list = res.data
        }
        this.checkinList = list
        if (list.length > 0) this.loadCheckinStatuses()
      }).catch(err => {
        console.error('[StudentDetail] checkinList失败:', err)
        this.checkinList = []
      }).finally(() => { this.checkinLoading = false })
    },
    loadCheckinStatuses() {
      if (!this.currentUser || !this.currentUser.id) return
      this.checkinList.forEach(checkin => {
        this.$axios.get(this.$httpUrl + '/courseActivity/checkin/studentStatus', {
          params: { checkinId: checkin.id, studentId: this.currentUser.id }
        }).then(res => {
          if (res.data && res.data.code === 0 && res.data.data) {
            const d = res.data.data
            if (d.checkedIn && d.record) {
              this.$set(this.checkinStatusMap, checkin.id, d.record.status || 'present')
              const t = d.record.checkin_time
              this.$set(this.checkinTimeMap, checkin.id, t ? t.substring(11, 19) : '')
            } else {
              this.$set(this.checkinStatusMap, checkin.id, false)
            }
          }
        }).catch(() => {})
      })
    },
    getRemainingTime(endTime) {
      if (!endTime) return '不限时'
      const now = new Date()
      const end = new Date(endTime)
      const diff = Math.floor((end - now) / 1000 / 60)
      if (diff <= 0) return '已结束'
      if (diff < 60) return diff + '分钟后结束'
      const hours = Math.floor(diff / 60)
      const mins = diff % 60
      return hours + '小时' + (mins > 0 ? mins + '分钟' : '') + '后结束'
    },

    // ==================== 发起签到 ====================
    startCheckin(row) {
      this.currentCheckinRow = row
      switch (row.checkin_type) {
        case 'qrcode': this.qrcodeCheckinVisible = true; break
        case 'code': this.codeInput = ''; this.codeCheckinVisible = true; break
        case 'photo': this.photoUrl = ''; this.photoCheckinVisible = true; break
        case 'gesture': this.resetGesture(); this.gestureCheckinVisible = true; break
      }
    },

    doCheckin(payload) {
      this.checkinSubmitting = true
      this.$axios.post(this.$httpUrl + '/courseActivity/checkin/participate', payload).then(res => {
        this.checkinSubmitting = false
        if (res.data && res.data.code === 0) {
          this.$message.success('签到成功')
          this.qrcodeCheckinVisible = false
          this.codeCheckinVisible = false
          this.photoCheckinVisible = false
          this.cancelGestureCheckin()
          this.loadCheckinList()
        } else {
          this.$message.warning(res.data.msg || '签到失败')
        }
      }).catch(() => {
        this.checkinSubmitting = false
        this.$message.error('签到失败')
      })
    },
    submitQrcodeCheckin() {
      this.doCheckin({ checkinId: this.currentCheckinRow.id, studentId: this.currentUser.id })
    },
    submitCodeCheckin() {
      if (!this.codeInput.trim()) { this.$message.warning('请输入签到码'); return }
      this.doCheckin({ checkinId: this.currentCheckinRow.id, studentId: this.currentUser.id, codeInput: this.codeInput.trim() })
    },
    onPhotoUploadSuccess(response) {
      if (response && response.code === 0) {
        this.photoUrl = response.url || response.data || ''
        if (!this.photoUrl && response.msg) this.$message.success('上传成功')
      } else {
        this.photoUrl = response && response.url ? response.url : (response && response.data ? response.data : '')
      }
      if (this.photoUrl) this.$message.success('照片上传成功')
    },
    onPhotoUploadError() { this.$message.error('照片上传失败') },
    cancelPhotoCheckin() { this.photoCheckinVisible = false; this.photoUrl = '' },
    submitPhotoCheckin() {
      if (!this.photoUrl) { this.$message.warning('请先上传照片'); return }
      this.doCheckin({ checkinId: this.currentCheckinRow.id, studentId: this.currentUser.id, photoUrl: this.photoUrl })
    },
    submitGestureCheckin() {
      if (!this.gestureInput) { this.$message.warning('请画出手势图案'); return }
      this.doCheckin({ checkinId: this.currentCheckinRow.id, studentId: this.currentUser.id, gestureInput: this.gestureInput })
    },

    // ==================== 作业 ====================
    loadHomeworkList() {
      this.homeworkLoading = true
      const params = { scheduleId: this.courseId, scheduleType: this.courseInfo?.scheduleType || this.courseInfo?.type || 'centralized' }
      console.log('[StudentDetail] loadHomeworkList params:', params)
      this.$axios.get(this.$httpUrl + '/courseActivity/homework/list', { params }).then(res => {
        console.log('[StudentDetail] homeworkList响应:', res.data)
        let list = []
        if (res.data && res.data.code === 0) { list = res.data.data || [] }
        else if (Array.isArray(res.data)) { list = res.data }
        this.homeworkList = list
      }).catch(err => { console.error('[StudentDetail] homeworkList失败:', err); this.homeworkList = [] }).finally(() => { this.homeworkLoading = false })
    },
    loadHomeworkSubmitStatuses() {
      if (!this.homeworkList || this.homeworkList.length === 0) return
      this.homeworkList.forEach(hw => {
        this.$axios.get(this.$httpUrl + '/courseActivity/homework/mySubmission', {
          params: { homeworkId: hw.id, studentId: this.currentUser.id }
        }).then(res => {
          if (res.data && res.data.submitted) {
            this.$set(this.submissionInfoMap, hw.id, res.data.submission)
          }
        }).catch(() => {})
      })
    },
    viewSubmission(homework) {
      this.currentHomework = homework
      this.currentSubmissionDetail = this.submissionInfoMap[homework.id] || {}
      this.submissionDetailDialogVisible = true
    },
    openSubmitHomework(homework) {
      this.currentHomework = homework
      this.submitForm = { content: '', fileUrl: '' }
      this.submitFileList = []
      this.submitHomeworkDialogVisible = true
    },
    handleSubmitFileUpload(response) {
      if (response.code === 0) { this.submitForm.fileUrl = response.data.url }
    },
    handleSubmitFileRemove() { this.submitForm.fileUrl = '' },
    doSubmitHomework() {
      this.$axios.post(this.$httpUrl + '/courseActivity/homework/submit', {
        homeworkId: this.currentHomework.id,
        studentId: this.currentUser.id,
        content: this.submitForm.content,
        fileUrl: this.submitForm.fileUrl || null
      }).then(res => {
        if (res.data && res.data.code === 0) {
          this.$message.success(res.data.msg || '提交成功')
          this.submitHomeworkDialogVisible = false
          this.loadHomeworkSubmitStatuses()
        } else { this.$message.warning(res.data.msg || '提交失败') }
      }).catch(() => { this.$message.error('提交失败') })
    },

    // ==================== 考试 ====================
    loadExamList() {
      this.examLoading = true
      const params = { scheduleId: this.courseId, scheduleType: this.courseInfo?.scheduleType || this.courseInfo?.type || 'centralized' }
      console.log('[StudentDetail] loadExamList params:', params)
      this.$axios.get(this.$httpUrl + '/courseActivity/exam/list', { params }).then(res => {
        let list = []
        if (res.data && res.data.code === 0) { list = res.data.data || [] }
        else if (Array.isArray(res.data)) { list = res.data }
        this.examList = list
      }).catch(err => { console.error('[StudentDetail] examList失败:', err); this.examList = [] }).finally(() => { this.examLoading = false })
    },

    // ==================== 讨论 ====================
    loadDiscussionList() {
      this.discussionLoading = true
      const params = { scheduleId: this.courseId, scheduleType: this.courseInfo?.scheduleType || this.courseInfo?.type || 'centralized' }
      console.log('[StudentDetail] loadDiscussionList params:', params)
      this.$axios.get(this.$httpUrl + '/courseActivity/discussion/list', { params }).then(res => {
        let list = []
        if (res.data && res.data.code === 0) { list = res.data.data || [] }
        else if (Array.isArray(res.data)) { list = res.data }
        this.discussionList = list
      }).catch(err => { console.error('[StudentDetail] discussionList失败:', err); this.discussionList = [] }).finally(() => { this.discussionLoading = false })
    },

    leaveCourse() {
      this.$confirm('确定要退出课程 ' + (this.courseInfo.courseName || '') + ' 吗？', '确认退出', {
        confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
      }).then(() => {
        this.$axios.post(this.$httpUrl + '/schedule/removeStudent', { scheduleId: this.courseInfo.id, studentId: this.currentUser.id }).then(res => {
          if (res.data && res.data.code === 0) { this.$message.success('退出成功'); this.goBack() }
          else { this.$message.warning(res.data.msg || '退出失败') }
        }).catch(() => { this.$message.error('退出失败') })
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.course-detail-page { padding: 24px; }
.detail-header { display: flex; align-items: center; gap: 16px; margin-bottom: 24px; }
.header-title { font-size: 20px; font-weight: 600; color: #303133; }
.detail-tabs .tab-content { padding: 10px 0; }
.more-section h4 { font-size: 15px; color: #303133; margin-bottom: 12px; }
.info-list { display: flex; flex-direction: column; gap: 8px; }
.info-item { display: flex; align-items: center; font-size: 14px; }
.info-item label { width: 80px; color: #909399; flex-shrink: 0; }
.info-item span { color: #303133; }
.gesture-grid { display: inline-block; cursor: pointer; user-select: none; border: 1px solid #E4E7ED; border-radius: 8px; padding: 4px; }
</style>